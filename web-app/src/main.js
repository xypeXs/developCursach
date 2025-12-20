const API_BASE = 'http://localhost:9080/trade-service';

// Инициализируем приложение при загрузке
document.addEventListener('DOMContentLoaded', function () {
    keycloak = new Keycloak({
        url: 'http://keycloak:8080',
        realm: 'TRADE',
        clientId: 'web-app'
    });

    keycloak.init({
        onLoad: 'check-sso'
    }).then(function (authenticated) {

        showPage();
        // Навигация
        window.addEventListener('hashchange', showPage);

        updateAuthButtons(authenticated)

        if (!authenticated) {
            alert('You are not signed in!');
        }

        // Обработчики событий
        document.getElementById('login-btn').addEventListener('click', () => {
            console.log('Login button clicked');
            keycloak.login();
        });

        document.getElementById('logout-btn').addEventListener('click', () => {
            console.log('Logout button clicked');
            keycloak.logout({redirectUri: window.location.origin});
        });

        // Create Storage
        document.getElementById('create-form').addEventListener('submit', async e => {
            e.preventDefault();
            const data = {
                address: document.getElementById('create-address').value,
                volumeCapacity: parseInt(document.getElementById('create-volume').value),
                weightCapacity: parseFloat(document.getElementById('create-weight').value)
            };
            try {
                if (authenticated) {
                    const result = await apiCall('POST', '/storage/create', data);
                    if (result !== null) {
                        document.getElementById('create-result').innerHTML = `<div class="alert alert-success">Created successfully! ID: ${result.storageId || 'N/A'}</div>`;
                        document.getElementById('create-form').reset();
                    }
                }
            } catch (err) {
                document.getElementById('create-result').innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
            }
        });

        // Manage Storage
        const manageId = document.getElementById('manage-id');
        document.getElementById('get-btn').addEventListener('click', async () => {
            const id = manageId.value;
            if (!id) return alert('Enter Storage ID');
            try {
                if (authenticated) {
                    const result = await apiCall('GET', `/storage/${id}`);
                    if (result !== null) {
                        document.getElementById('manage-result').innerHTML = `<div class="alert alert-info">Storage Info: ${JSON.stringify(result)}</div>`;
                        if (result) {
                            document.getElementById('update-address').value = result.address || '';
                            document.getElementById('update-volume').value = result.volumeCapacity || '';
                            document.getElementById('update-weight').value = result.weightCapacity || '';
                            document.getElementById('update-form').style.display = 'block';
                        }
                    }
                }
            } catch (err) {
                document.getElementById('manage-result').innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
                document.getElementById('update-form').style.display = 'none';
            }
        });

        document.getElementById('update-form').addEventListener('submit', async e => {
            e.preventDefault();
            const id = manageId.value;
            const data = {
                address: document.getElementById('update-address').value,
                volumeCapacity: parseInt(document.getElementById('update-volume').value),
                weightCapacity: parseFloat(document.getElementById('update-weight').value)
            };
            try {
                if (authenticated) {
                    await apiCall('PUT', `/storage/${id}`, data);
                    document.getElementById('manage-result').innerHTML = `<div class="alert alert-success">Updated successfully</div>`;
                }
            } catch (err) {
                document.getElementById('manage-result').innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
            }
        });

        document.getElementById('delete-btn').addEventListener('click', async () => {
            const id = manageId.value;
            if (!id || !confirm('Are you sure you want to delete this storage?')) return;
            try {
                if (authenticated) {
                    await apiCall('DELETE', `/storage/${id}`);
                    document.getElementById('manage-result').innerHTML = `<div class="alert alert-success">Deleted successfully</div>`;
                    document.getElementById('update-form').style.display = 'none';
                    document.getElementById('update-form').reset();
                }
            } catch (err) {
                document.getElementById('manage-result').innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
            }
        });

// View Goods
        document.getElementById('get-goods-btn').addEventListener('click', async () => {
            const id = document.getElementById('goods-id').value;
            if (!id) return alert('Enter Storage ID');
            try {
                if (authenticated) {
                    const goods = await apiCall('GET', `/storage/${id}/goods/list`);
                    const tbody = document.getElementById('goods-table').querySelector('tbody');
                    tbody.innerHTML = '';

                    if (goods !== null && Array.isArray(goods) && goods.length > 0) {
                        goods.forEach(g => {
                            const row = `<tr><td>${g.goodInfo.id || 'N/A'}</td><td>${g.goodInfo.name || 'N/A'}</td><td>${g.quantity || 'N/A'}</td></tr>`;
                            tbody.innerHTML += row;
                        });
                        document.getElementById('goods-table').style.display = 'table';
                        document.getElementById('goods-result').innerHTML = '';
                    } else {
                        document.getElementById('goods-table').style.display = 'none';
                        document.getElementById('goods-result').innerHTML = `<div class="alert alert-info">No goods found in this storage</div>`;
                    }
                }
            } catch (err) {
                document.getElementById('goods-table').style.display = 'none';
                document.getElementById('goods-result').innerHTML = `<div class="alert alert-danger">${err.message}</div>`;
            }
        });

        // API call helper
        async function apiCall(method, path, body = null) {
            try {
                const headers = {
                    'Authorization': `Bearer ${keycloak.token}`,
                    'Content-Type': 'application/json'
                };

                const options = {
                    method: method,
                    headers: headers,
                    credentials: 'include' // Важно для передачи cookies
                };

                if (body && (method === 'POST' || method === 'PUT')) {
                    options.body = JSON.stringify(body);
                }

                console.log('Making API call:', method, `${API_BASE}${path}`);
                const res = await fetch(`${API_BASE}${path}`, options);

                if (!res.ok) {
                    const errorText = await res.text().catch(() => res.statusText);
                    throw new Error(`Error ${res.status}: ${errorText}`);
                }

                if (res.status === 204 || method === 'DELETE') {
                    return null;
                }

                const contentType = res.headers.get('content-type');
                if (contentType && contentType.includes('application/json')) {
                    return await res.json();
                } else {
                    return await res.text();
                }
            } catch (err) {
                console.error('API call failed:', err);
                throw err;
            }
        }

    }).catch(err => {
        console.error('Failed to initialize Keycloak:', err);
        // updateAuthButtons(false);
        // showPage();
    });
})

function updateAuthButtons(authenticated) {
    if (authenticated) {
        document.getElementById('login-btn').style.display = 'none';
        document.getElementById('logout-btn').style.display = 'inline-block';
        if (keycloak.tokenParsed && keycloak.tokenParsed.preferred_username) {
            document.getElementById('user-info').textContent = `Logged in as: ${keycloak.tokenParsed.preferred_username}`;
            document.getElementById('user-info').style.display = 'inline';
        }
    } else {
        document.getElementById('login-btn').style.display = 'inline-block';
        document.getElementById('logout-btn').style.display = 'none';
        document.getElementById('user-info').style.display = 'none';
    }
}

function showPage() {
    let hash = window.location.hash || '#create';
    // Извлекаем только часть страницы до OIDC параметров
    const pagePart = hash.slice(1).split('&')[0];
    const cleanPagePart = pagePart.split('?')[0];

    document.querySelectorAll('[id$="-page"]').forEach(el => el.style.display = 'none');
    const pageId = cleanPagePart + '-page';
    const elem = document.getElementById(pageId);
    if (elem) {
        elem.style.display = 'block';
    } else {
        console.error('Page not found:', pageId);
        document.getElementById('create-page').style.display = 'block';
    }
}