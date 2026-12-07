$(document).ready(function () {
    const createModal = new bootstrap.Modal(document.getElementById('createProductModal'));
    const updateModal = new bootstrap.Modal(document.getElementById('updateProductModal'));
    let productCache = {};
    let categoriesList = [];

    function escapeHtml(text) {
        if (text === null || text === undefined) return '';
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#039;');
    }

    function formatCurrency(value) {
        return Number(value || 0).toLocaleString('vi-VN') + ' ₫';
    }

    function showAlert(message, type) {
        const html = `
            <div class="alert alert-${type} alert-dismissible fade show" role="alert">
                ${escapeHtml(message)}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>`;
        $('#alertContainer').html(html);
    }

    function loadCategoryOptions() {
        return $.ajax({
            url: `${contextPath}/api/category`,
            type: 'GET',
            dataType: 'json',
            success: function (res) {
                categoriesList = Array.isArray(res) ? res : (res.body || []);
                const filterOpts = ['<option value="">-- Tất cả danh mục --</option>'];
                const formOpts = [];

                categoriesList.forEach(c => {
                    const opt = `<option value="${c.categoryId}">${escapeHtml(c.categoryName)}</option>`;
                    filterOpts.push(opt);
                    formOpts.push(opt);
                });

                $('#filterCategorySelect').html(filterOpts.join(''));
                $('#newProductCategory').html(formOpts.join(''));
                $('#editProductCategory').html(formOpts.join(''));
            }
        });
    }

    function loadProducts() {
        const keyword = $('#searchProductInput').val().trim();
        const categoryId = $('#filterCategorySelect').val();
        const params = new URLSearchParams();
        if (categoryId) params.append('categoryId', categoryId);
        else if (keyword) params.append('keyword', keyword);

        const query = params.toString();
        const url = query ? `${contextPath}/api/product?${query}` : `${contextPath}/api/product`;

        $.ajax({
            url: url,
            type: 'GET',
            dataType: 'json',
            success: function (res) {
                const list = Array.isArray(res) ? res : (res.body || []);
                productCache = {};
                $('#productCount').text(list.length);

                if (list.length === 0) {
                    $('#productTableBody').html(
                        '<tr><td colspan="9" class="text-center py-4 text-muted">Không có sản phẩm nào.</td></tr>'
                    );
                    return;
                }

                const rows = list.map(p => {
                    productCache[p.productId] = p;
                    const imgHtml = p.images
                        ? `<img src="${contextPath}/admin/products/images/${encodeURIComponent(p.images)}" class="thumb-img" alt="product">`
                        : `<span class="thumb-placeholder"><i class="fa-solid fa-box"></i></span>`;
                    const catName = p.category ? p.category.categoryName : 'Chưa phân loại';
                    const statusBadge = p.status === 1
                        ? '<span class="badge bg-success">Đang bán</span>'
                        : '<span class="badge bg-secondary">Ngừng bán</span>';

                    return `
                        <tr>
                            <td class="fw-semibold">#${p.productId}</td>
                            <td>${imgHtml}</td>
                            <td>
                                <div class="fw-semibold">${escapeHtml(p.productName)}</div>
                                <small class="text-muted">${escapeHtml(p.description)}</small>
                            </td>
                            <td><span class="badge bg-info text-dark">${escapeHtml(catName)}</span></td>
                            <td class="text-end fw-semibold text-primary">${formatCurrency(p.unitPrice)}</td>
                            <td class="text-center">${p.discount || 0}%</td>
                            <td class="text-center">${p.quantity}</td>
                            <td class="text-center">${statusBadge}</td>
                            <td class="text-end">
                                <button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-prod" data-id="${p.productId}">
                                    <i class="fa-solid fa-pen"></i>
                                </button>
                                <button type="button" class="btn btn-sm btn-outline-danger btn-delete-prod" data-id="${p.productId}">
                                    <i class="fa-solid fa-trash"></i>
                                </button>
                            </td>
                        </tr>`;
                });
                $('#productTableBody').html(rows.join(''));
            },
            error: function (xhr) {
                showAlert('Không thể tải danh sách Product: ' + (xhr.responseText || xhr.statusText), 'danger');
            }
        });
    }

    // Open Add Modal
    $('#btnOpenAddProduct').on('click', function () {
        if (categoriesList.length === 0) {
            showAlert('Vui lòng tạo ít nhất 1 Category trước khi thêm sản phẩm!', 'warning');
            return;
        }
        $('#addProductForm')[0].reset();
        createModal.show();
    });

    // Submit Add Product
    $('#addProductForm').on('submit', function (e) {
        e.preventDefault();
        const formData = new FormData(this);
        $.ajax({
            url: `${contextPath}/api/product/addProduct`,
            type: 'POST',
            data: formData,
            dataType: 'json',
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                createModal.hide();
                showAlert(res.message || 'Thêm sản phẩm thành công!', 'success');
                loadProducts();
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Thêm sản phẩm thất bại!', 'danger');
            }
        });
    });

    // Open Edit Modal
    $(document).on('click', '.btn-edit-prod', function () {
        const id = $(this).data('id');
        const p = productCache[id];
        if (!p) return;

        $('#updateProductForm')[0].reset();
        $('#editProductId').val(p.productId);
        $('#editProductName').val(p.productName);
        $('#editProductCategory').val(p.category ? p.category.categoryId : '');
        $('#editUnitPrice').val(p.unitPrice);
        $('#editDiscount').val(p.discount);
        $('#editQuantity').val(p.quantity);
        $('#editStatus').val(p.status);
        $('#editDescription').val(p.description);
        updateModal.show();
    });

    // Submit Update Product
    $('#updateProductForm').on('submit', function (e) {
        e.preventDefault();
        const formData = new FormData(this);
        $.ajax({
            url: `${contextPath}/api/product/updateProduct`,
            type: 'PUT',
            data: formData,
            dataType: 'json',
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                updateModal.hide();
                showAlert(res.message || 'Cập nhật sản phẩm thành công!', 'success');
                loadProducts();
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Cập nhật sản phẩm thất bại!', 'danger');
            }
        });
    });

    // Delete Product
    $(document).on('click', '.btn-delete-prod', function () {
        const id = $(this).data('id');
        if (!confirm('Bạn có chắc muốn xóa Product #' + id + '?')) {
            return;
        }
        $.ajax({
            url: `${contextPath}/api/product/deleteProduct?productId=${encodeURIComponent(id)}`,
            type: 'DELETE',
            dataType: 'json',
            success: function (res) {
                showAlert(res.message || 'Xóa sản phẩm thành công!', 'success');
                loadProducts();
            },
            error: function (xhr) {
                const msg = xhr.responseJSON ? xhr.responseJSON.message : xhr.responseText;
                showAlert(msg || 'Xóa sản phẩm thất bại!', 'danger');
            }
        });
    });

    // Search / Filter / Reset
    $('#btnSearchProduct').on('click', function () {
        $('#filterCategorySelect').val('');
        loadProducts();
    });
    $('#searchProductInput').on('keypress', function (e) {
        if (e.which === 13) {
            $('#filterCategorySelect').val('');
            loadProducts();
        }
    });
    $('#filterCategorySelect').on('change', function () {
        $('#searchProductInput').val('');
        loadProducts();
    });
    $('#btnResetProduct').on('click', function () {
        $('#searchProductInput').val('');
        $('#filterCategorySelect').val('');
        loadProducts();
    });

    loadCategoryOptions().always(loadProducts);
});
