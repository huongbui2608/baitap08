$(document).ready(function () {
    const createModal = new bootstrap.Modal(document.getElementById('createCategoryModal'));
    const updateModal = new bootstrap.Modal(document.getElementById('updateCategoryModal'));
    let categoryCache = {};

    function escapeHtml(text) {
        if (text === null || text === undefined) return '';
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }

    function showAlert(message, type) {
        const html = `
            <div class="alert alert-${type} alert-dismissible fade show" role="alert">
                ${escapeHtml(message)}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>`;
        $('#alertContainer').html(html);
    }

    function loadCategories(keyword = '') {
        const url = keyword
            ? `${contextPath}/api/category?keyword=${encodeURIComponent(keyword)}`
            : `${contextPath}/api/category`;

        $.ajax({
            url: url,
            type: 'GET',
            dataType: 'json',
            success: function (res) {
                const list = Array.isArray(res) ? res : (res.body || []);
                categoryCache = {};
                $('#categoryCount').text(list.length);

                if (list.length === 0) {
                    $('#categoryTableBody').html(
                        '<tr><td colspan="4" class="text-center py-4 text-muted">Không có danh mục nào.</td></tr>'
                    );
                    return;
                }

                const rows = list.map(cat => {
                    categoryCache[cat.categoryId] = cat;
                    const iconHtml = cat.icon
                        ? `<img src="${contextPath}/admin/categories/images/${encodeURIComponent(cat.icon)}" class="thumb-img" alt="icon">`
                        : `<span class="thumb-placeholder"><i class="fa-solid fa-image"></i></span>`;

                    return `
                        <tr>
                            <td class="fw-semibold">#${cat.categoryId}</td>
                            <td>${iconHtml}</td>
                            <td class="fw-medium">${escapeHtml(cat.categoryName)}</td>
                            <td class="text-end">
                                <button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-cat" data-id="${cat.categoryId}">
                                    <i class="fa-solid fa-pen"></i> Sửa
                                </button>
                                <button type="button" class="btn btn-sm btn-outline-danger btn-delete-cat" data-id="${cat.categoryId}">
                                    <i class="fa-solid fa-trash"></i> Xóa
                                </button>
                            </td>
                        </tr>`;
                });
                $('#categoryTableBody').html(rows.join(''));
            },
            error: function (xhr) {
                showAlert('Không thể tải danh sách Category: ' + (xhr.responseText || xhr.statusText), 'danger');
            }
        });
    }

    // Open Add Modal
    $('#btnOpenAddCategory').on('click', function () {
        $('#addCategoryForm')[0].reset();
        createModal.show();
    });

    // Submit Add Category
    $('#addCategoryForm').on('submit', function (e) {
        e.preventDefault();
        const formData = new FormData(this);
        $.ajax({
            url: `${contextPath}/api/category/addCategory`,
            type: 'POST',
            data: formData,
            dataType: 'json',
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                createModal.hide();
                showAlert(res.message || 'Thêm Category thành công!', 'success');
                loadCategories($('#searchCategoryInput').val().trim());
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Thêm Category thất bại!', 'danger');
            }
        });
    });

    // Open Edit Modal
    $(document).on('click', '.btn-edit-cat', function () {
        const id = $(this).data('id');
        const cat = categoryCache[id];
        if (!cat) return;

        $('#updateCategoryForm')[0].reset();
        $('#editCategoryId').val(cat.categoryId);
        $('#editCategoryName').val(cat.categoryName);
        $('#editCategoryInfo').html(
            `<strong>ID:</strong> ${cat.categoryId} | <strong>Tên:</strong> ${escapeHtml(cat.categoryName)} | <strong>Icon:</strong> ${escapeHtml(cat.icon || 'Chưa có')}`
        );
        updateModal.show();
    });

    // Submit Update Category
    $('#updateCategoryForm').on('submit', function (e) {
        e.preventDefault();
        const formData = new FormData(this);
        $.ajax({
            url: `${contextPath}/api/category/updateCategory`,
            type: 'PUT',
            data: formData,
            dataType: 'json',
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                updateModal.hide();
                showAlert(res.message || 'Cập nhật Category thành công!', 'success');
                loadCategories($('#searchCategoryInput').val().trim());
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Cập nhật Category thất bại!', 'danger');
            }
        });
    });

    // Delete Category
    $(document).on('click', '.btn-delete-cat', function () {
        const id = $(this).data('id');
        if (!confirm('Bạn có chắc muốn xóa Category #' + id + ' (và các sản phẩm thuộc danh mục này)?')) {
            return;
        }
        $.ajax({
            url: `${contextPath}/api/category/deleteCategory?categoryId=${encodeURIComponent(id)}`,
            type: 'DELETE',
            dataType: 'json',
            success: function (res) {
                showAlert(res.message || 'Xóa Category thành công!', 'success');
                loadCategories($('#searchCategoryInput').val().trim());
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Xóa Category thất bại!', 'danger');
            }
        });
    });

    // Search & Reset
    $('#btnSearchCategory').on('click', function () {
        loadCategories($('#searchCategoryInput').val().trim());
    });
    $('#searchCategoryInput').on('keypress', function (e) {
        if (e.which === 13) loadCategories($(this).val().trim());
    });
    $('#btnResetCategory').on('click', function () {
        $('#searchCategoryInput').val('');
        loadCategories('');
    });

    loadCategories();
});
