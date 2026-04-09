// spa-router.js

window.loadPage = async (pageName) => {
    try {
        console.log(`🔄 Переключение на: ${pageName}`);

        // 1. Загружаем HTML
        const response = await fetch(`/${pageName}`);
        const html = await response.text();

        // 2. Парсим и берём только <main>
        const parser = new DOMParser();
        const doc = parser.parseFromString(html, 'text/html');
        const newMain = doc.querySelector('main');

        if (!newMain) throw new Error('Тег <main> не найден');

        // 3. Подменяем контент
        document.querySelector('main').replaceWith(newMain.cloneNode(true));

        // 4. Меняем URL в строке
        history.pushState({ page: pageName }, '', `/${pageName}`);

        // 5. Обновляем подсветку сайдбара
        updateSidebarActive(pageName);

        // 6. === ЗАПУСКАЕМ НУЖНУЮ ФУНКЦИЮ ===
        if (pageName === 'admin' && typeof window.initAdminPage === 'function') {
            window.initAdminPage();
        } else if (pageName === 'user' && typeof window.initUserPage === 'function') {
            window.initUserPage();
        }

    } catch (error) {
        console.error(`❌ Ошибка навигации:`, error);
        // Если что-то сломалось, делаем обычную перезагрузку как страховку
        window.location.href = `/${pageName}`;
    }
};

function updateSidebarActive(pageName) {
    document.querySelectorAll('.nav-link[data-page]').forEach(link => {
        const isActive = link.dataset.page === pageName;
        link.classList.toggle('active', isActive);
        link.classList.toggle('bg-primary', isActive);
        link.classList.toggle('text-white', isActive);
        link.classList.toggle('rounded', isActive);
        link.classList.toggle('text-primary', !isActive);
    });
}

// Перехват кликов
document.addEventListener('click', (e) => {
    const link = e.target.closest('a.nav-link[data-page]');
    if (link) {
        e.preventDefault();
        loadPage(link.dataset.page);
    }
});

// Кнопки браузера "Назад/Вперёд"
window.addEventListener('popstate', (e) => {
    if (e.state?.page) loadPage(e.state.page);
});