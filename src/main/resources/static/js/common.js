/* =====================================================
   API 工具类
   ===================================================== */

const API_BASE_URL = '/hotel-share/api';

const Api = {
    token: localStorage.getItem('token'),

    setToken(token) {
        this.token = token;
        localStorage.setItem('token', token);
    },

    clearToken() {
        this.token = null;
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
    },

    getUserInfo() {
        const info = localStorage.getItem('userInfo');
        return info ? JSON.parse(info) : null;
    },

    setUserInfo(info) {
        localStorage.setItem('userInfo', JSON.stringify(info));
    },

    async request(url, options = {}) {
        const headers = {
            'Content-Type': 'application/json',
            ...options.headers
        };

        const token = localStorage.getItem('token');
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const fullUrl = `${API_BASE_URL}${url}`;
            console.log('Request URL:', fullUrl);
            console.log('Request headers:', headers);
            console.log('Request options:', options);
            
            const response = await fetch(fullUrl, {
                ...options,
                headers,
                credentials: 'include'
            });

            console.log('Response status:', response.status);
            console.log('Response headers:', response.headers);

            const text = await response.text();
            console.log('Response text:', text);
            
            let data;
            try {
                data = JSON.parse(text);
            } catch (e) {
                console.error('JSON parse error:', e);
                return { code: 500, message: '服务器返回非JSON格式: ' + text.substring(0, 100) };
            }

            return data;
        } catch (error) {
            console.error('API Error:', error);
            return { code: 500, message: '网络错误: ' + error.message };
        }
    },

    get(url) {
        return this.request(url, { method: 'GET' });
    },

    post(url, data) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    put(url, data) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    delete(url) {
        return this.request(url, { method: 'DELETE' });
    },

    // 用户相关API
    user: {
        register: (data) => Api.post('/user/register', data),
        login: (data) => Api.post('/user/login', data),
        resetPassword: (data) => Api.post('/user/reset-password', data),
        getInfo: () => Api.get('/user/info'),
        updateInfo: (data) => Api.put('/user/info', data),
        changePassword: (data) => Api.put('/user/password', data),
        getTags: () => Api.get('/user/tags'),
        updateTags: (data) => Api.post('/user/tags', data),
        submitAuth: (data) => Api.post('/user/auth', data)
    },

    // 酒店相关API
    hotel: {
        getList: (params) => Api.get(`/hotel/list?${new URLSearchParams(params)}`),
        getById: (id) => Api.get(`/hotel/${id}`)
    },

    // 房间相关API
    room: {
        search: (data) => Api.post('/room/search', data),
        getById: (id) => Api.get(`/room/${id}`)
    },

    // 需求相关API
    demand: {
        create: (data) => Api.post('/demand/create', data),
        getPool: (params) => Api.get(`/demand/pool?${new URLSearchParams(params)}`),
        join: (id) => Api.post(`/demand/${id}/join`, {}),
        leave: (id) => Api.post(`/demand/${id}/leave`, {})
    },

    // 匹配相关API
    match: {
        createRequest: (data) => Api.post('/match/request', data),
        getRecommendations: (params) => Api.get(`/match/recommendations?${new URLSearchParams(params)}`),
        getReceived: () => Api.get('/match/received'),
        updateStatus: (id, data) => Api.put(`/match/${id}/status`, data),
        getPartner: (id) => Api.get(`/match/${id}/partner`),
        getPoster: (requestId) => Api.get(`/match/poster?requestId=${requestId}`)
    },

    // 订单相关API
    order: {
        create: (data) => Api.post('/order/create', data),
        getList: (params) => Api.get(`/order/list?${new URLSearchParams(params)}`),
        getById: (id) => Api.get(`/order/${id}`),
        cancel: (id) => Api.put(`/order/${id}/cancel`),
        getHistory: () => Api.get('/order/history')
    },

    // 社交广场API
    posts: {
        create: (data) => Api.post('/post/create', data),
        getList: (params) => Api.get(`/post/list?current=${params.page || 1}&size=${params.size || 10}`),
        getById: (id) => Api.get(`/post/${id}`),
        like: (id) => Api.post(`/post/${id}/like`),
        delete: (id) => Api.delete(`/post/${id}`),
        getComments: (id, params) => Api.get(`/post/${id}/comments?${new URLSearchParams(params || {})}`),
        createComment: (data) => Api.post('/comment/create', data),
        deleteComment: (id) => Api.delete(`/comment/${id}`),
        likeComment: (id) => Api.post(`/comment/${id}/like`),
        getCommentReplies: (id) => Api.get(`/comment/${id}/replies`),
        toggleFavorite: (id) => Api.post(`/posts/${id}/favorite/toggle`),
        getFavorites: (params) => Api.get(`/user/favorites?${new URLSearchParams(params || {})}`)
    },

    // 联系请求API
    contact: {
        send: (data) => Api.post('/contact/send', data),
        getReceived: () => Api.get('/contact/received'),
        getSent: () => Api.get('/contact/sent'),
        handle: (id, status) => Api.put(`/contact/${id}/handle`, { status })
    },

    // 通知API
    notification: {
        getList: (params) => Api.get(`/notification/list?${new URLSearchParams(params || {})}`),
        getUnreadCount: () => Api.get('/notification/unread-count'),
        markAsRead: (id) => Api.put(`/notification/${id}/read`),
        markAllAsRead: () => Api.put('/notification/read-all'),
        delete: (id) => Api.delete(`/notification/${id}`)
    },

    // 举报API
    report: {
        submit: (data) => Api.post('/report/submit', data),
        check: (reportType, relatedId) => Api.get(`/report/check?reportType=${reportType}&relatedId=${relatedId}`)
    },

    // 管理员API
    admin: {
        resetPassword: () => Api.post('/admin/reset-admin-password'),
        check: () => Api.get('/admin/check'),
        getUserList: () => Api.get('/admin/user/list'),
        updateUserStatus: (id, status) => Api.put(`/admin/user/${id}/status`, { status }),
        getHotelList: () => Api.get('/admin/hotel/list'),
        addHotel: (data) => Api.post('/admin/hotel', data),
        updateHotel: (id, data) => Api.put(`/admin/hotel/${id}`, data),
        deleteHotel: (id) => Api.delete(`/admin/hotel/${id}`),
        getRoomList: (params) => Api.get(`/admin/room/list?${new URLSearchParams(params || {})}`),
        addRoom: (data) => Api.post('/admin/room', data),
        updateRoom: (id, data) => Api.put(`/admin/room/${id}`, data),
        deleteRoom: (id) => Api.delete(`/admin/room/${id}`),
        getOrderList: (params) => Api.get(`/admin/order/list?${new URLSearchParams(params || {})}`),
        updateOrderStatus: (id, status) => Api.put(`/admin/order/${id}/status`, { status }),
        deleteOrder: (id) => Api.delete(`/admin/order/${id}`),
        getPostList: (params) => Api.get(`/admin/post/list?${new URLSearchParams(params || {})}`),
        deletePost: (id) => Api.delete(`/admin/post/${id}`),
        addRoom: (data) => Api.post('/admin/room', data),
        updateRoom: (id, data) => Api.put(`/admin/room/${id}`, data),
        deleteRoom: (id) => Api.delete(`/admin/room/${id}`),
        getRooms: (params) => Api.get(`/admin/room/list?${new URLSearchParams(params)}`),
        getOrders: (params) => Api.get(`/admin/order/list?${new URLSearchParams(params)}`),
        updateOrderStatus: (id, data) => Api.put(`/admin/order/${id}/status`, data),
        getMatchList: (params) => Api.get(`/admin/match/list?${new URLSearchParams(params)}`),
        getOccupancyStats: () => Api.get('/admin/stats/occupancy'),
        getMatchRateStats: () => Api.get('/admin/stats/match-rate'),
        getRevenueStats: () => Api.get('/admin/stats/revenue'),
        getReportList: (params) => Api.get(`/admin/report/list?${new URLSearchParams(params || {})}`),
        handleReport: (id, data) => Api.put(`/admin/report/${id}/handle`, data)
    }
};

/* =====================================================
   工具函数
   ===================================================== */

const Utils = {
    formatDate(date) {
        if (!date) return '';
        const d = new Date(date);
        return d.toLocaleDateString('zh-CN');
    },

    formatDateTime(dateTime) {
        if (!dateTime) return '';
        const d = new Date(dateTime);
        return d.toLocaleString('zh-CN');
    },

    formatPrice(price) {
        return parseFloat(price).toFixed(2);
    },

    getQueryParam(name) {
        const params = new URLSearchParams(window.location.search);
        return params.get(name);
    },

    showMessage(message, type = 'info') {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.textContent = message;
        toast.style.cssText = `
            position: fixed;
            top: 90px;
            left: 50%;
            transform: translateX(-50%);
            padding: 12px 24px;
            border-radius: 8px;
            color: white;
            font-size: 14px;
            z-index: 9999;
            animation: fadeIn 0.3s ease;
        `;

        const colors = {
            success: '#22c55e',
            error: '#ef4444',
            warning: '#f59e0b',
            info: '#2563eb'
        };
        toast.style.background = colors[type] || colors.info;

        document.body.appendChild(toast);
        setTimeout(() => {
            toast.style.animation = 'fadeOut 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    },

    checkLogin() {
        if (!Api.token) {
            window.location.href = '/hotel-share/login.html';
            return false;
        }
        return true;
    },

    getCurrentUser() {
        const info = localStorage.getItem('userInfo');
        return info ? JSON.parse(info) : null;
    },

    logout() {
        Api.clearToken();
        window.location.href = '/hotel-share/login.html';
    },

    initDateConstraints(checkInId, checkOutId) {
        const checkInInput = document.getElementById(checkInId);
        const checkOutInput = document.getElementById(checkOutId);
        
        if (!checkInInput || !checkOutInput) {
            console.warn('initDateConstraints: 未找到日期输入框', checkInId, checkOutId);
            return;
        }
        
        const today = new Date().toISOString().split('T')[0];
        
        checkInInput.min = today;
        checkOutInput.min = today;
        
        checkInInput.addEventListener('change', function() {
            const checkInDate = this.value;
            
            if (checkInDate) {
                checkOutInput.min = checkInDate;
                
                const currentCheckOut = checkOutInput.value;
                if (currentCheckOut && currentCheckOut < checkInDate) {
                    checkOutInput.value = '';
                    Utils.showMessage('退房日期已清空，请重新选择', 'warning');
                }
            }
        });
        
        checkOutInput.addEventListener('change', function() {
            const checkInDate = checkInInput.value;
            const checkOutDate = this.value;
            
            if (checkInDate && checkOutDate && checkOutDate < checkInDate) {
                this.value = '';
                Utils.showMessage('退房日期不能早于入住日期', 'error');
            }
        });
    }
};

/* =====================================================
   导航栏组件
   ===================================================== */

function renderNavbar() {
    const user = Api.getUserInfo();
    const currentPage = window.location.pathname.split('/').pop() || 'index.html';

    const navbarContainer = document.getElementById('navbar');
    if (!navbarContainer) return;

    navbarContainer.innerHTML = '';

    const nav = document.createElement('nav');
    nav.className = 'navbar';

    const brandLink = document.createElement('a');
    brandLink.href = 'index.html';
    brandLink.className = 'navbar-brand';
    
    const logo = document.createElement('div');
    logo.className = 'logo';
    logo.textContent = '🏨';
    
    const brandText = document.createElement('span');
    brandText.textContent = '酒店拼房';
    
    brandLink.appendChild(logo);
    brandLink.appendChild(brandText);
    nav.appendChild(brandLink);

    const menu = document.createElement('div');
    menu.className = 'navbar-menu';
    menu.id = 'navbarMenu';
    
    const homeLink = document.createElement('a');
    homeLink.href = 'index.html';
    homeLink.className = currentPage === 'index.html' ? 'active' : '';
    homeLink.textContent = '首页';
    menu.appendChild(homeLink);
    
    const squareLink = document.createElement('a');
    squareLink.href = 'square.html';
    squareLink.className = currentPage === 'square.html' ? 'active' : '';
    squareLink.textContent = '拼房广场';
    menu.appendChild(squareLink);
    
    const demandLink = document.createElement('a');
    demandLink.href = 'demands.html';
    demandLink.className = currentPage === 'demands.html' ? 'active' : '';
    demandLink.textContent = '需求池';
    menu.appendChild(demandLink);
    
    if (user) {
        const matchLink = document.createElement('a');
        matchLink.href = 'my-matches.html';
        matchLink.textContent = '我的拼房';
        menu.appendChild(matchLink);
    }
    
    nav.appendChild(menu);

    if (user) {
        const userDiv = document.createElement('div');
        userDiv.className = 'navbar-user';
        
        const notificationIcon = document.createElement('div');
        notificationIcon.className = 'notification-icon';
        notificationIcon.style.cssText = 'position: relative; margin-right: 16px; cursor: pointer;';
        notificationIcon.innerHTML = '🔔';
        notificationIcon.onclick = () => window.location.href = 'notifications.html';
        
        const unreadBadge = document.createElement('span');
        unreadBadge.id = 'navUnreadBadge';
        unreadBadge.className = 'unread-badge';
        unreadBadge.style.cssText = 'position: absolute; top: -8px; right: -8px; min-width: 18px; height: 18px; padding: 0 4px; background: #ef4444; color: white; border-radius: 9px; font-size: 11px; font-weight: 600; display: none; align-items: center; justify-content: center;';
        notificationIcon.appendChild(unreadBadge);
        
        userDiv.appendChild(notificationIcon);
        
        const dropdown = document.createElement('div');
        dropdown.className = 'dropdown';
        
        const avatar = document.createElement('div');
        avatar.className = 'avatar';
        avatar.textContent = user.username ? user.username.charAt(0).toUpperCase() : 'U';
        
        const dropdownMenu = document.createElement('div');
        dropdownMenu.className = 'dropdown-menu';
        
        const profileLink = document.createElement('a');
        profileLink.href = 'profile.html';
        profileLink.textContent = '个人中心';
        dropdownMenu.appendChild(profileLink);
        
        const ordersLink = document.createElement('a');
        ordersLink.href = 'my-orders.html';
        ordersLink.textContent = '我的订单';
        dropdownMenu.appendChild(ordersLink);
        
        if (user.role === 1) {
            const adminLink = document.createElement('a');
            adminLink.href = 'admin.html';
            adminLink.textContent = '管理后台';
            dropdownMenu.appendChild(adminLink);
        }
        
        const logoutLink = document.createElement('a');
        logoutLink.href = 'javascript:void(0)';
        logoutLink.className = 'danger';
        logoutLink.textContent = '退出登录';
        logoutLink.onclick = Utils.logout;
        dropdownMenu.appendChild(logoutLink);
        
        dropdown.appendChild(avatar);
        dropdown.appendChild(dropdownMenu);
        userDiv.appendChild(dropdown);
        nav.appendChild(userDiv);
    } else {
        const loginMenu = document.createElement('div');
        loginMenu.className = 'navbar-menu';
        
        const loginLink = document.createElement('a');
        loginLink.href = 'login.html';
        loginLink.className = 'btn-login';
        loginLink.textContent = '登录 / 注册';
        loginMenu.appendChild(loginLink);
        nav.appendChild(loginMenu);
    }

    const toggle = document.createElement('div');
    toggle.className = 'navbar-toggle';
    toggle.onclick = toggleMobileMenu;
    
    for (let i = 0; i < 3; i++) {
        const span = document.createElement('span');
        toggle.appendChild(span);
    }
    
    nav.appendChild(toggle);
    navbarContainer.appendChild(nav);
}

function toggleMobileMenu() {
    const menu = document.getElementById('navbarMenu');
    if (menu) {
        menu.classList.toggle('active');
    }
}

/* =====================================================
   页脚组件
   ===================================================== */

function renderFooter() {
    const footerHTML = `
        <footer class="footer">
            <div class="footer-content">
                <div class="footer-section">
                    <h3>关于我们</h3>
                    <p>酒店拼房平台致力于为用户提供安全、便捷的拼房服务，让旅途更加经济实惠。</p>
                    <div class="social-links">
                        <a href="#">📱</a>
                        <a href="#">💬</a>
                        <a href="#">📧</a>
                    </div>
                </div>
                
                <div class="footer-section">
                    <h3>快速链接</h3>
                    <ul>
                        <li><a href="index.html">首页</a></li>
                        <li><a href="square.html">拼房广场</a></li>
                        <li><a href="#">帮助中心</a></li>
                        <li><a href="#">联系我们</a></li>
                    </ul>
                </div>
                
                <div class="footer-section">
                    <h3>安全保障</h3>
                    <ul>
                        <li><a href="#">实名认证</a></li>
                        <li><a href="#">信用体系</a></li>
                        <li><a href="#">隐私政策</a></li>
                        <li><a href="#">服务协议</a></li>
                    </ul>
                </div>
                
                <div class="footer-section">
                    <h3>联系方式</h3>
                    <ul>
                        <li>客服电话：400-123-4567</li>
                        <li>工作时间：9:00 - 21:00</li>
                        <li>邮箱：support@hotelshare.com</li>
                    </ul>
                </div>
            </div>
            
            <div class="footer-bottom">
                <p>&copy; 2024 酒店拼房平台 版权所有</p>
            </div>
        </footer>
    `;

    const footerContainer = document.getElementById('footer');
    if (footerContainer) {
        footerContainer.innerHTML = footerHTML;
    }
}

/* =====================================================
   模态框组件
   ===================================================== */

const Modal = {
    show(options) {
        const { title, content, onConfirm, onCancel, confirmText = '确认', cancelText = '取消' } = options;

        const modalHTML = `
            <div class="modal-overlay active" id="customModal">
                <div class="modal">
                    <div class="modal-header">
                        <h3>${title}</h3>
                        <button class="modal-close" onclick="Modal.hide()">✕</button>
                    </div>
                    <div class="modal-body">
                        ${content}
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" onclick="Modal.hide()">${cancelText}</button>
                        <button class="btn btn-primary" id="modalConfirm">${confirmText}</button>
                    </div>
                </div>
            </div>
        `;

        document.body.insertAdjacentHTML('beforeend', modalHTML);

        const confirmBtn = document.getElementById('modalConfirm');
        if (confirmBtn && onConfirm) {
            confirmBtn.addEventListener('click', () => {
                onConfirm();
                Modal.hide();
            });
        }
    },

    hide() {
        const modal = document.getElementById('customModal');
        if (modal) {
            modal.remove();
        }
    }
};

/* =====================================================
   页面初始化
   ===================================================== */

document.addEventListener('DOMContentLoaded', () => {
    renderNavbar();
    renderFooter();
    loadUnreadCount();
});

async function loadUnreadCount() {
    if (!Api.token) return;
    
    try {
        const result = await Api.notification.getUnreadCount();
        if (result.code === 200) {
            const badge = document.getElementById('navUnreadBadge');
            if (badge) {
                if (result.data.count > 0) {
                    badge.style.display = 'flex';
                    badge.textContent = result.data.count > 99 ? '99+' : result.data.count;
                } else {
                    badge.style.display = 'none';
                }
            }
        }
    } catch (e) {
        console.error('Failed to load unread count:', e);
    }
}
