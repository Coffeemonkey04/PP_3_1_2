window.initAdminPage = function() {
    console.log('🛠 Инициализация Admin Page');
    loadUsers();
    loadRolesForSelect('addRoles');
    setupEventListeners();
};

document.addEventListener('DOMContentLoaded', () => {
    window.initAdminPage();
});

// --- TAB SWITCHING ---
window.switchTab = function(tabName) {
    // Обновляем визуальное состояние вкладок
    const usersTab = document.getElementById('tab-users');
    const addTab = document.getElementById('tab-add');

    if (tabName === 'users') {
        usersTab.className = 'nav-link active bg-white border-top border-start border-end border-bottom-0 rounded-top';
        usersTab.style.cssText = 'margin-bottom: -1px; border-color: #dee2e6;';
        addTab.className = 'nav-link text-primary border-0';
        addTab.style.cssText = '';

        document.getElementById('users-table-view').style.display = 'block';
        document.getElementById('add-user-view').style.display = 'none';
    } else {
        addTab.className = 'nav-link active bg-white border-top border-start border-end border-bottom-0 rounded-top';
        addTab.style.cssText = 'margin-bottom: -1px; border-color: #dee2e6;';
        usersTab.className = 'nav-link text-primary border-0';
        usersTab.style.cssText = '';

        document.getElementById('users-table-view').style.display = 'none';
        document.getElementById('add-user-view').style.display = 'block';

        // Загружаем роли для select, если ещё не загружены
        if (document.getElementById('addRoles').options.length === 0) {
            loadRolesForSelect('addRoles');
        }
    }
};

// --- LOAD ROLES FOR SELECT ---
async function loadRolesForSelect(selectId) {
    try {
        // Загружаем всех пользователей, чтобы извлечь уникальные роли
        const users = await apiCall('/api/admin/users');
        const allRoles = new Map();

        users.forEach(u => {
            if (u.roles) {
                u.roles.forEach(r => {
                    const roleName = r.name.replace('ROLE_', '');
                    allRoles.set(r.id, roleName);
                });
            }
        });

        const select = document.getElementById(selectId);
        select.innerHTML = Array.from(allRoles)
            .map(([id, name]) => `<option value="${id}">${name}</option>`)
            .join('');
    } catch (e) {
        console.warn('Не удалось загрузить роли:', e);
        // Fallback: хардкод, если эндпоинт ролей не настроен
        const select = document.getElementById(selectId);
        select.innerHTML = '<option value="1">ADMIN</option><option value="2">USER</option>';
    }
}

// --- FETCH HELPERS ---
function getCsrfHeaders() {
    const token = document.querySelector('meta[name="_csrf"]')?.content;
    const header = document.querySelector('meta[name="_csrf_header"]')?.content;
    return token && header ? { [header]: token, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };
}

async function apiCall(url, method = 'GET', body = null) {
    const config = { method, headers: getCsrfHeaders() };
    if (body) config.body = JSON.stringify(body);
    const res = await fetch(url, config);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.status === 204 ? null : res.json();
}

// --- DATA LOADING ---
async function loadUsers() {
    try {
        const users = await apiCall('/api/admin/users');
        const tbody = document.getElementById('users-table-body');
        tbody.innerHTML = users.map(u => `
            <tr>
                <td>${u.id}</td>
                <td>${u.firstName}</td>
                <td>${u.lastName}</td>
                <td>${u.age}</td>
                <td>${u.email}</td>
                <td>${u.formattedRoles || u.roles.map(r => r.name.replace('ROLE_', '')).join(', ')}</td>
                <td><button class="btn btn-sm" style="background:#17a2b8;color:#fff" onclick="openEditModal(${u.id})">Edit</button></td>
                <td><button class="btn btn-sm btn-danger" onclick="openDeleteModal(${u.id}, '${u.firstName} ${u.lastName}')">Delete</button></td>
            </tr>
        `).join('');
    } catch (e) { console.error('Load users failed:', e); }
}

async function loadRolesForSelects() {
    try {
        const users = await apiCall('/api/admin/users');
        const allRoles = new Map();
        users.forEach(u => u.roles.forEach(r => allRoles.set(r.id, r.name.replace('ROLE_', ''))));

        ['addRoles', 'editRoles'].forEach(id => {
            const select = document.getElementById(id);
            select.innerHTML = Array.from(allRoles).map(([rid, rname]) =>
                `<option value="${rid}">${rname}</option>`
            ).join('');
        });
    } catch (e) { console.warn('Roles load skipped (optional):', e); }
}

// --- MODALS & ACTIONS ---
window.openEditModal = async (id) => {
    try {
        const u = await apiCall(`/api/admin/users/${id}`);

        // Заполняем поля
        document.getElementById('editId').value = u.id;
        document.getElementById('editIdDisplay').value = u.id;
        document.getElementById('editFirstName').value = u.firstName;
        document.getElementById('editLastName').value = u.lastName;
        document.getElementById('editAge').value = u.age;
        document.getElementById('editEmail').value = u.email;
        document.getElementById('editPassword').value = '';

        // === ЗАГРУЖАЕМ РОЛИ В SELECT ===
        const roleSelect = document.getElementById('editRoles');

        // Очищаем и загружаем роли (если ещё не загружены)
        if (roleSelect.options.length === 0) {
            await loadRolesForSelect('editRoles');
        }

        // Выделяем текущие роли пользователя
        Array.from(roleSelect.options).forEach(opt => {
            const roleId = parseInt(opt.value);
            opt.selected = u.roles.some(r => r.id === roleId);
        });
        // =================================

        new bootstrap.Modal(document.getElementById('editModal')).show();
    } catch (e) {
        console.error('Edit load failed:', e);
    }
};

// === ГЛОБАЛЬНЫЕ ФУНКЦИИ (доступны из HTML onclick) ===

// Открытие модального окна удаления с данными пользователя
window.openDeleteModal = async (id, name) => {
    console.log('🗑️ Открытие удаления для:', id, name);

    try {
        // Загружаем полные данные пользователя
        const user = await apiCall(`/api/admin/users/${id}`);

        // Заполняем поля в модальном окне
        document.getElementById('deleteId').value = user.id;
        document.getElementById('deleteIdDisplay').value = user.id;
        document.getElementById('deleteFirstName').value = user.firstName;
        document.getElementById('deleteLastName').value = user.lastName;
        document.getElementById('deleteAge').value = user.age;
        document.getElementById('deleteEmail').value = user.email;

        // Форматируем роли
        const rolesText = user.formattedRoles ||
            (user.roles ? user.roles.map(r => r.name.replace('ROLE_', '')).join(', ') : '');
        document.getElementById('deleteRole').value = rolesText;

        // Показываем модальное окно
        const modalEl = document.getElementById('deleteModal');
        if (modalEl) {
            const existingModal = bootstrap.Modal.getInstance(modalEl);
            if (existingModal) {
                existingModal.dispose();
            }
            new bootstrap.Modal(modalEl).show();
        }
    } catch (error) {
        console.error('❌ Ошибка загрузки данных пользователя:', error);
        alert('Не удалось загрузить данные пользователя');
    }
};

function setupEventListeners() {
    // === ВКЛАДКА "New User" ===
    const btnOpenAdd = document.getElementById('btn-open-add');
    if (btnOpenAdd) {
        btnOpenAdd.onclick = (e) => {
            e.preventDefault();
            document.getElementById('addForm')?.reset();
            switchTab('add');
        };
    }

    // === ОТПРАВКА ФОРМЫ ДОБАВЛЕНИЯ ===
    const addForm = document.getElementById('addForm');
    if (addForm) {
        addForm.replaceWith(addForm.cloneNode(true));

        document.getElementById('addForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new FormData(e.target);

            const roleSelect = document.getElementById('addRoles');
            const roleIds = Array.from(roleSelect.selectedOptions)
                .map(option => parseInt(option.value, 10))
                .filter(id => !isNaN(id));

            const user = {
                firstName: formData.get('firstName'),
                lastName: formData.get('lastName'),
                age: parseInt(formData.get('age')),
                email: formData.get('email'),
                password: formData.get('password'),
                roleIds: roleIds
            };

            try {
                await apiCall('/api/admin/users', 'POST', user);
                e.target.reset();
                switchTab('users');
                loadUsers();
            } catch (error) {
                console.error('❌ Ошибка:', error);
                alert('Ошибка: ' + error.message);
            }
        });
    }

    // === EDIT FORM ===
    const editForm = document.getElementById('editForm');
    if (editForm) {
        editForm.onsubmit = async (e) => {
            e.preventDefault();
            const id = document.getElementById('editId').value;
            const data = Object.fromEntries(new FormData(e.target));
            data.roleIds = Array.from(e.target.roleIds.selectedOptions).map(o => +o.value);
            if (!data.password) delete data.password;

            try {
                await apiCall(`/api/admin/users/${id}`, 'PUT', data);
                const modal = bootstrap.Modal.getInstance(document.getElementById('editModal'));
                if (modal) modal.hide();
                loadUsers();
            } catch (error) {
                console.error('❌ Ошибка при редактировании:', error);
            }
        };
    }

    // === DELETE CONFIRM BUTTON ===
    const confirmDeleteBtn = document.getElementById('confirmDeleteBtn');
    if (confirmDeleteBtn) {
        confirmDeleteBtn.onclick = async () => {
            const id = document.getElementById('deleteId').value;
            console.log('🗑️ Подтверждение удаления ID:', id);

            try {
                await apiCall(`/api/admin/users/${id}`, 'DELETE');
                const modal = bootstrap.Modal.getInstance(document.getElementById('deleteModal'));
                if (modal) modal.hide();
                loadUsers();
            } catch (error) {
                console.error('❌ Ошибка при удалении:', error);
                alert('Не удалось удалить пользователя');
            }
        };
    }
}