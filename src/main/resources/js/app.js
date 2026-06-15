// 💡 백엔드와 완벽하게 대칭을 이루는 전체 150종 마스터 카탈로그 가상 스냅샷
    const mockNormalProducts = [];
    const mockRareProducts = [];
    const mockMasterProducts = []; // 통합 검색용 풀
    const API_BASE = window.location.origin;
    let cart = {}; // 🛒 productId를 key로 쓰는 장바구니
    let draftCart = {};
    let selectedProduct = null;
    let selectedStore = null;
    let nearbyStores = [];
    let orderHistory = [];
    let selectedOrderFilter = "ALL";

    (function generate150Products() {
        const normalSpecs = [
            ["정통 참치김밥", 3200], ["매콤 불고기김밥", 3500], ["치즈 삼각김밥", 1700],
            ["제육 도시락", 5200], ["햄치즈 샌드위치", 3600], ["컵라면 소컵", 1400],
            ["컵라면 큰컵", 1900], ["감자칩 오리지널", 1700], ["초코바", 1200],
            ["민트 젤리", 1500], ["생수 500ml", 900], ["탄산수 레몬", 1300],
            ["아메리카노 캔커피", 1500], ["바나나우유", 1800], ["이온음료", 2000],
            ["두유", 1600], ["핫팩", 1000], ["휴대용 물티슈", 1200],
            ["여행용 칫솔세트", 2500], ["치약", 3500], ["마스크 5매입", 3000],
            ["밴드", 2500], ["소독 티슈", 2200], ["종량제 봉투 10L", 500],
            ["우산", 6500], ["건전지 AA 2입", 3200], ["C타입 충전 케이블", 5900],
            ["이어폰", 9900], ["보조배터리 5000mAh", 14900], ["USB 메모리 32GB", 8900],
            ["볼펜 3입", 1800], ["형광펜", 1200], ["미니 노트", 2000],
            ["A4 파일", 1500], ["택배 박스 소형", 1200], ["테이프", 1800],
            ["섬유탈취제", 5500], ["휴대용 세제", 2500], ["면도기", 4500],
            ["렌즈 세척액", 6500], ["스타킹", 3500], ["양말", 2900],
            ["반려동물 간식", 3200], ["고양이 캔", 2500], ["커피 필터", 2800],
            ["종이컵", 2000], ["일회용 숟가락", 1000], ["샐러드", 4500],
            ["삶은 달걀 2입", 1900], ["프로틴 음료", 2900]
        ];

        let pIdCounter = 1;
        normalSpecs.forEach(([name, price]) => {
            mockNormalProducts.push({ id: 2000 + pIdCounter, name, price, category: inferProductCategory(name) });
            pIdCounter++;
        });

        const rareSpecs = [
            ["두바이 초콜릿", 6500], ["마라 로제 컵라면", 2800], ["트러플 감자칩", 3200],
            ["제로 하이볼향 음료", 2500], ["수박 식혜", 2200], ["한정판 캐릭터 키링", 7900],
            ["랜덤 포토카드 팩", 5900], ["미니 블루투스 스피커", 19900], ["급속 충전 어댑터", 12900],
            ["여행용 멀티 어댑터", 15900], ["프리미엄 숙취해소제", 5000], ["콜라겐 젤리", 2800],
            ["비건 단백질바", 3300], ["무설탕 아이스크림", 3500], ["향수 공병", 3900],
            ["휴대용 얼룩 제거펜", 4200], ["초소형 손전등", 6900], ["방수 파우치", 4900],
            ["캐리어 네임택", 3900], ["반려동물 배변봉투", 3500]
        ];

        let rareCounter = 1;
        rareSpecs.forEach(([name, price]) => {
            mockRareProducts.push({ id: 5000 + rareCounter, name, price, category: inferProductCategory(name) });
            rareCounter++;
        });

        // 마스터 풀 통합 (총 150종)
        mockMasterProducts.push(...mockNormalProducts, ...mockRareProducts);
    })();

    let currentView = "main";
    let map, userMarker, userRadiusCircle, storeMarkers = [];
    let markerCoordinateUsage = {};
    let isManualLocationMode = false;
    let isLoggedIn = false;
    let currentUserId = 1;
    let selectedStoreCategory = "전체";
    let selectedCartCategory = "전체";
    let checkoutSelection = {};
    let orderStatusTimer = null;
    let storeSearchEntry = "product";
    let cartEntryView = "main";
    let selectedStoreStock = {};
    let selectedStoreProducts = [];
    let modalResolve = null;
    let lastStoreSearchProductId = null;
    let currentLocationMode = "기본 위치";
    let lastOrderStatusUpdatedAt = null;

    function inferProductCategory(name) {
        if (/(김밥|도시락|샌드위치|라면|샐러드|달걀)/.test(name)) return "간편식";
        if (/(생수|탄산수|커피|우유|음료|두유|식혜)/.test(name)) return "음료";
        if (/(감자칩|초코|젤리|아이스크림|단백질바)/.test(name)) return "간식";
        if (/(물티슈|칫솔|치약|마스크|밴드|소독|세제|면도기|렌즈|스타킹|양말|탈취제|얼룩)/.test(name)) return "생활/위생";
        if (/(충전|이어폰|배터리|USB|스피커|어댑터|손전등)/.test(name)) return "전자소품";
        if (/(볼펜|형광펜|노트|파일|박스|테이프|컵|숟가락)/.test(name)) return "문구/잡화";
        if (/(반려동물|고양이)/.test(name)) return "반려동물";
        return "기타";
    }

    function showAppModal(message, options = {}) {
        return new Promise(resolve => {
            const backdrop = document.getElementById("app-modal-backdrop");
            const title = document.getElementById("app-modal-title");
            const messageBox = document.getElementById("app-modal-message");
            const actions = document.getElementById("app-modal-actions");

            modalResolve = resolve;
            title.innerText = options.title || "알림";
            messageBox.innerText = message;
            actions.innerHTML = "";

            if (options.confirm) {
                actions.innerHTML = `
                    <button class="app-modal-cancel" onclick="closeAppModal(false)">취소</button>
                    <button onclick="closeAppModal(true)">확인</button>`;
            } else {
                actions.innerHTML = `<button onclick="closeAppModal(true)">확인</button>`;
            }

            backdrop.style.display = "flex";
        });
    }

    function closeAppModal(result) {
        document.getElementById("app-modal-backdrop").style.display = "none";
        if (modalResolve) {
            modalResolve(result);
            modalResolve = null;
        }
    }

    function appAlert(message, title) {
        return showAppModal(message, { title });
    }

    function appConfirm(message, title) {
        return showAppModal(message, { title, confirm: true });
    }

    function updateLocationStatus(label) {
        currentLocationMode = label;
        const status = document.getElementById("location-status");
        if (status) status.innerText = `위치: ${label}`;
    }

    function getCartTotalQuantity() {
        return Object.values(cart).reduce((sum, item) => sum + item.qty, 0);
    }

    function cloneCart(sourceCart) {
        const cloned = {};
        Object.entries(sourceCart || {}).forEach(([productId, item]) => {
            cloned[productId] = {
                product: { ...item.product },
                qty: item.qty
            };
        });
        return cloned;
    }

    function getDraftCartTotalQuantity() {
        return Object.values(draftCart).reduce((sum, item) => sum + item.qty, 0);
    }

    function updateStickyCartButton() {
        const button = document.getElementById("sticky-cart-button");
        if (!button) return;

        const totalQty = currentView === "store-detail" ? getDraftCartTotalQuantity() : getCartTotalQuantity();
        button.innerText = totalQty > 0 ? `장바구니에 담고 이동 · ${totalQty}개` : "장바구니에 담고 이동";
    }

    function syncCartItemToServer(productId, quantity) {
        if (!selectedStore) {
            return Promise.resolve({ status: "FAIL", message: "선택된 매장이 없습니다." });
        }
        const body = `userId=${currentUserId}&storeId=${selectedStore.id}&productId=${productId}&quantity=${quantity}`;
        return fetch(`${API_BASE}/api/cart/items`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded; charset=utf-8"
            },
            body
        })
            .then(res => res.json())
            .catch(error => {
                console.error("장바구니 DB 동기화 실패:", error);
                return { status: "FAIL", message: "장바구니 저장 중 통신 오류가 발생했습니다." };
            });
    }

    function clearServerCart() {
        return fetch(`${API_BASE}/api/cart/clear`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded; charset=utf-8"
            },
            body: `userId=${currentUserId}`
        }).catch(error => console.error("장바구니 DB 비우기 실패:", error));
    }

    function syncCurrentCartSnapshotToServer() {
        if (!selectedStore) return;
        return clearServerCart().then(() => {
            return Promise.all(Object.values(cart).map(item => syncCartItemToServer(item.product.id, item.qty)));
        });
    }

    async function commitDraftCartAndGoCart() {
        cart = cloneCart(draftCart);
        checkoutSelection = {};
        Object.values(cart).forEach(item => {
            checkoutSelection[item.product.id] = true;
        });

        await syncCurrentCartSnapshotToServer();
        updateStickyCartButton();
        goCartUI("store-detail");
    }

    function loadCartFromServer(renderIfCartView = true) {
        return fetch(`${API_BASE}/api/cart?userId=${currentUserId}`)
            .then(res => res.json())
            .then(data => {
                if (!data || data.status !== "SUCCESS" || !data.cart) {
            cart = {};
            draftCart = {};
            checkoutSelection = {};
            updateStickyCartButton();
            return;
                }

                selectedStore = {
                    id: data.cart.storeId,
                    name: data.cart.storeName,
                    lat: selectedStore?.lat || userLat,
                    lon: selectedStore?.lon || userLon
                };
                cart = {};
                draftCart = {};
                checkoutSelection = {};
                (data.items || []).forEach(item => {
                    const product = {
                        id: item.productId,
                        name: item.name,
                        price: item.price,
                        imageUrl: item.imageUrl || "",
                        category: inferProductCategory(item.name)
                    };
                    cart[product.id] = { product, qty: item.quantity };
                    checkoutSelection[product.id] = true;
                });
                draftCart = cloneCart(cart);
                updateStickyCartButton();
                if (renderIfCartView && currentView === "cart") goCartUI();
            })
            .catch(error => console.error("장바구니 DB 복원 실패:", error));
    }

    function loadOrdersFromServer() {
        fetch(`${API_BASE}/api/orders?userId=${currentUserId}`)
            .then(res => res.json())
            .then(orders => {
                orderHistory = (orders || []).map(order => {
                    const items = {};
                    (order.items || []).forEach(item => {
                        const product = {
                            id: item.productId,
                            name: item.name,
                            price: item.orderedPrice,
                            category: inferProductCategory(item.name)
                        };
                        items[product.id] = { product, qty: item.quantity };
                    });
                    return {
                        id: order.id,
                        time: formatOrderTime(order.createdAt),
                        store: order.storeName || `매장 ${order.storeId}`,
                        items,
                        barcode: order.pickupBarcode,
                        status: order.status
                    };
                });
                if (currentView === "orders") goOrderListUI(false);
                startOrderStatusPolling();
            })
            .catch(error => console.error("주문내역 DB 복원 실패:", error));
    }

    function formatOrderTime(createdAt) {
        if (!createdAt) return new Date().toLocaleTimeString();
        const date = new Date(createdAt);
        return Number.isNaN(date.getTime()) ? createdAt : date.toLocaleTimeString();
    }

    // 📍 글로벌 좌표 변수
    let userLat = 36.12845; // GPS 차단이나 대기 시 사용할 기본값 (구미역 시내)
    let userLon = 128.34120;
    const DEFAULT_LAT = 36.12845;
    const DEFAULT_LON = 128.34120;
    const LAST_LOCATION_KEY = "kimbap.lastLocation";

    window.onload = function() {
        restoreLastLocation();
        // 1. 기본 시내 중심 지도로 엔진 먼저 안전하게 초기화
        map = L.map('map').setView([userLat, userLon], 16);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);

        // 2. 내 위치 표시 마커 초기화 (파란색 원으로 변경)
        userMarker = L.circleMarker([userLat, userLon], {
            radius: 7,
            fillColor: "#0077ff", // 🔵 파란색 점으로 교정
            color: "#fff",
            weight: 2,
            fillOpacity: 1
        }).addTo(map).bindPopup("내 위치 (GPS 조회 중...)");

        // ✨ [핵심 보안관 1]: 웹이 켜지자마자 지도가 회색/빈 화면으로 뻗는 현상 원천 차단
        // 브라우저가 HTML 렌더링을 끝마칠 시간을 0.1초 준 뒤, 지도의 크기를 강제로 리프레시합니다.
        setTimeout(() => {
            if (map) {
                map.invalidateSize();
            }
        }, 100);

        map.on("click", function(e) {
            if (!isManualLocationMode) return;
            setUserLocation(e.latlng.lat, e.latlng.lng, "지도에서 선택한 내 위치", 500, true);
            isManualLocationMode = false;
            document.getElementById("manual-location-banner").style.display = "none";
        });

        // 로그인 전에는 지도와 위치 조회를 시작하지 않습니다.
    };

    function login() {
        const loginId = document.getElementById("login-id").value.trim();
        const loginPassword = document.getElementById("login-password").value.trim();

        if (!loginId || !loginPassword) {
            appAlert("아이디와 비밀번호를 입력하세요.");
            return;
        }

        fetch(`${API_BASE}/api/login`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded; charset=utf-8"
            },
            body: `loginId=${encodeURIComponent(loginId)}&password=${encodeURIComponent(loginPassword)}`
        })
            .then(res => res.json())
            .then(data => {
                if (!data || data.status !== "SUCCESS") {
                    appAlert(data?.message || "로그인에 실패했습니다.");
                    return;
                }
                isLoggedIn = true;
                currentUserId = data.userId;
                switchView("main", "Where Is My Kimbap", false, true);
                loadCartFromServer();
                loadOrdersFromServer();
                retryGps();
            })
            .catch(error => {
                console.error("로그인 실패:", error);
                appAlert("로그인 서버와 통신에 실패했습니다.");
            });
    }

    function restoreLastLocation() {
        try {
            const saved = JSON.parse(localStorage.getItem(LAST_LOCATION_KEY) || "null");
            if (saved && Number.isFinite(saved.lat) && Number.isFinite(saved.lon)) {
                userLat = saved.lat;
                userLon = saved.lon;
                updateLocationStatus(saved.label || "마지막 위치");
            }
        } catch (error) {
            console.warn("마지막 위치 복원 실패:", error);
        }
    }

    function setUserLocation(lat, lon, label, radiusMeters, moveMap) {
        userLat = lat;
        userLon = lon;
        try {
            localStorage.setItem(LAST_LOCATION_KEY, JSON.stringify({ lat, lon, label }));
        } catch (error) {
            console.warn("마지막 위치 저장 실패:", error);
        }

        if (userMarker) {
            userMarker.setLatLng([userLat, userLon]).bindPopup(label).openPopup();
        }

        if (userRadiusCircle) {
            map.removeLayer(userRadiusCircle);
        }
        userRadiusCircle = L.circle([userLat, userLon], {
            color: '#00b894',
            fillOpacity: 0.1,
            radius: radiusMeters || 500
        }).addTo(map);

        if (moveMap) {
            map.setView([userLat, userLon], 16);
        }
        setTimeout(() => { map.invalidateSize(); }, 50);
        updateLocationStatus(label);

        if (currentView === "store-search") {
            setTimeout(() => {
                fetchNearbyStores(lastStoreSearchProductId);
            }, 80);
        }
    }

    function isProbablyWrongGps(lat, lon, accuracy) {
        const isFarFromGumi = lat < 35.9 || lat > 36.35 || lon < 128.15 || lon > 128.55;
        const isTooBroad = accuracy && accuracy > 1000;
        return isFarFromGumi || isTooBroad;
    }

    function retryGps() {
        setUserLocation(userLat || DEFAULT_LAT, userLon || DEFAULT_LON, currentLocationMode === "기본 위치" ? "마지막 위치로 즉시 시작" : currentLocationMode, 500, true);
        requestGpsPosition(true);
    }

    function requestGpsPosition(highAccuracy) {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                function(position) {
                    const gpsLat = position.coords.latitude;
                    const gpsLon = position.coords.longitude;
                    const accuracy = position.coords.accuracy;

                    if (isProbablyWrongGps(gpsLat, gpsLon, accuracy)) {
                        setUserLocation(36.12845, 128.34120, "GPS 정확도가 낮아 기본 위치로 보정됨", 500, true);
                        appAlert("현재 위치 정확도가 낮아 기본 위치로 보정했습니다. 정확한 위치가 필요하면 지도에서 선택을 눌러 직접 지정하세요.");
                        return;
                    }

                    setUserLocation(gpsLat, gpsLon, `실제 내 위치 (오차 약 ${Math.round(accuracy)}m)`, Math.max(accuracy, 500), true);
                    console.log(`🎯 실제 GPS 동기화 완료: 위도 ${userLat}, 경도 ${userLon}, 오차 ${accuracy}m`);
                },
                function(error) {
                    console.warn("⚠️ GPS 위치 조회에 실패했습니다:", error.message);
                    if (highAccuracy && error.code === error.TIMEOUT) {
                        console.warn("⏱️ 고정밀 GPS 조회가 지연되어 일반 위치 조회로 재시도합니다.");
                        requestGpsPosition(false);
                        return;
                    }
                    setUserLocation(userLat || DEFAULT_LAT, userLon || DEFAULT_LON, "GPS를 사용할 수 없어 마지막 위치 사용", 500, true);
                },
                { enableHighAccuracy: highAccuracy, timeout: highAccuracy ? 4000 : 3000, maximumAge: 300000 }
            );
        } else {
            setUserLocation(DEFAULT_LAT, DEFAULT_LON, "브라우저가 위치 기능을 지원하지 않아 기본 위치 사용", 500, true);
        }
    }

    function enableManualLocation() {
        isManualLocationMode = true;
        document.getElementById("manual-location-banner").style.display = "block";
        appAlert("지도에서 현재 위치로 사용할 지점을 눌러주세요.");
    }

    function calculateDistanceMeters(lat1, lon1, lat2, lon2) {
        const earthRadiusMeters = 6371000;
        const dLat = (lat2 - lat1) * Math.PI / 180;
        const dLon = (lon2 - lon1) * Math.PI / 180;
        const rLat1 = lat1 * Math.PI / 180;
        const rLat2 = lat2 * Math.PI / 180;

        const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(rLat1) * Math.cos(rLat2) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2);
        const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(earthRadiusMeters * c);
    }

    function normalizeStoreCoordinates(store) {
        let lat = Number(store.lat);
        let lon = Number(store.lon);

        // 경북 구미 데이터는 위도 약 36, 경도 약 128입니다. 값이 뒤집힌 경우를 방어합니다.
        if (lat > 90 && lon <= 90) {
            const temp = lat;
            lat = lon;
            lon = temp;
        }

        return { ...store, lat, lon };
    }

    function getVisibleMarkerLatLng(store) {
        const key = `${store.lat.toFixed(5)},${store.lon.toFixed(5)}`;
        const usedCount = markerCoordinateUsage[key] || 0;
        markerCoordinateUsage[key] = usedCount + 1;

        if (usedCount === 0) {
            return [store.lat, store.lon];
        }

        const angle = usedCount * 1.35;
        const offset = 0.00013 * Math.ceil(usedCount / 2);
        return [
            store.lat + Math.sin(angle) * offset,
            store.lon + Math.cos(angle) * offset
        ];
    }

    // 🔀 라우팅 전환 엔진 (레이아웃 튕김 및 가시성 버그 완벽 수정본)
    function switchView(viewName, title, showX, showMap) {
        currentView = viewName;
        document.getElementById("view-title").innerText = title;
        document.getElementById("global-x-btn").style.visibility = showX ? "visible" : "hidden";

        // 💡 [레이아웃 보정]: 지도를 끄고 켤 때 화면이 깨지거나 밀리는 현상을 방지하기 위해 가시성을 칼같이 제어합니다.
        const mapWrapper = document.getElementById("map-wrapper");
        if (mapWrapper) {
            if (showMap) {
                mapWrapper.style.display = "block";
                mapWrapper.style.height = "420px"; // 지도 영역 높이 강제 고정
            } else {
                mapWrapper.style.display = "none";
                mapWrapper.style.height = "0px";
            }
        }

        // 모든 뷰 숨기고 해당하는 뷰만 활성화
        document.querySelectorAll('.ui-view').forEach(v => {
            v.classList.remove('active-view');
            v.style.display = "none"; // 💡 CSS 의존도를 낮추고 자바스크립트로 직접 숨김 가드 침
        });

        const targetView = document.getElementById(`view-${viewName}`);
        if (targetView) {
            targetView.classList.add('active-view');
            targetView.style.display = "flex"; // 💡 상세 보기 등 활성화된 뷰만 플렉스 레이아웃 강제 부여
            targetView.style.flexDirection = "column";
        }

        // ✨ 지도가 켜지는 타이밍에 브라우저 렌더링 큐를 기다렸다가 크기를 강제 동기화
        if (showMap && map) {
            setTimeout(() => {
                map.invalidateSize();
            }, 100);
        }
    }

    // 🔙 역방향 내비게이션 X 버튼 및 결제 완료 후 복귀 핸들러
    function handleBackNavigation() {
        if (currentView === "search") switchView("main", "Where Is My Kimbap", false, true);
        else if (currentView === "store-search") {
            if (storeSearchEntry === "nearby") switchView("main", "Where Is My Kimbap", false, true);
            else switchView("search", "검색 창", true, false);
        }
        else if (currentView === "store-detail") {
            draftCart = cloneCart(cart);
            updateStickyCartButton();
            switchView("store-search", "주변 매장 검색", true, true);
        }
        else if (currentView === "cart") {
            if (cartEntryView === "store-detail") switchView("store-detail", "편의점 상품", true, false);
            else switchView("main", "Where Is My Kimbap", false, true);
        }
        else if (currentView === "checkout") switchView("cart", "장바구니 내역", true, false);
        else if (currentView === "order-complete") switchView("main", "Where Is My Kimbap", false, true);
        else if (currentView === "orders") switchView("main", "Where Is My Kimbap", false, true);
        else if (currentView === "barcode") switchView("orders", "주문 내역 로그", true, false);
    }

    // 2️⃣ [검색창 UI] 유사 단어 파싱 필터링 진입
    function goSearchUI() {
        const keyword = document.getElementById("main-search-input").value.trim();
        if(!keyword) { appAlert("물품명을 입력하세요!"); return; }

        const filtered = mockMasterProducts.filter(p => p.name.includes(keyword));
        const listDiv = document.getElementById("search-results-list");
        listDiv.innerHTML = "";

        if(filtered.length === 0) {
            listDiv.innerHTML = `<div class='card'>🚨 '${keyword}' 문구를 포함하는 상품이 200종 카탈로그에 없습니다.</div>`;
        } else {
            filtered.forEach(prod => {
                listDiv.innerHTML += `
                    <div class="list-item">
                        <div class="product-meta">
                            <span>🍱 ${prod.name}</span>
                            <span class="product-price">${prod.price.toLocaleString()}원</span>
                        </div>
                        <button onclick="searchNearbyStores(${prod.id})">확인</button>
                    </div>`;
            });
        }
        switchView("search", "검색 창", true, false);
    }

    // 3️⃣ [주변 매장 검색 UI] 하버사인 연동 및 지도상 마커 핀 바인딩
    function searchNearbyAllStores() {
        storeSearchEntry = "nearby";
        selectedProduct = null;
        lastStoreSearchProductId = null;
        fetchNearbyStores(null);
    }

    function searchNearbyStores(productId) {
        selectedProduct = mockMasterProducts.find(p => p.id === productId);
        if (!selectedProduct) {
            appAlert("선택한 상품 정보를 찾을 수 없습니다.");
            return;
        }
        storeSearchEntry = "product";
        lastStoreSearchProductId = selectedProduct.id;
        fetchNearbyStores(selectedProduct.id);
    }

    function fetchNearbyStores(productId) {
        lastStoreSearchProductId = productId;
        const modeLabel = document.getElementById("store-search-mode-label");
        if (modeLabel) {
            modeLabel.innerText = selectedProduct
                ? `${selectedProduct.name} 재고 보유 매장 · 반경 500m 가까운 순`
                : "주변 전체 편의점 · 반경 500m 가까운 순";
        }
        // 기존 지도에 찍혀있던 핀 마커 깔끔하게 청소
        storeMarkers.forEach(m => map.removeLayer(m));
        storeMarkers = [];
        markerCoordinateUsage = {};

        // UI 화면을 주변 매장 검색 탭으로 즉시 안전하게 전환
        switchView("store-search", "주변 매장 검색", true, true);
        const listDiv = document.getElementById("nearby-stores-list");
        if (listDiv) {
            listDiv.innerHTML = "<div class='card'>주변 편의점 위치를 불러오는 중입니다.</div>";
        }

        // 비동기 위치 정보 누락 방지 안전 가드
        if (!userLat || !userLon || isNaN(userLat) || isNaN(userLon)) {
            userLat = DEFAULT_LAT; // 프로토타입 검증용 학교/구미역 디폴트 기준점
            userLon = DEFAULT_LON;
        }

        const productQuery = productId ? `&productId=${productId}` : "";
        fetch(`${API_BASE}/api/stores?lat=${userLat}&lon=${userLon}${productQuery}`)
            .then(res => res.json())
            .then(stores => {
                nearbyStores = (stores || []).map(normalizeStoreCoordinates);
                listDiv.innerHTML = "";

                if (!stores || stores.length === 0) {
                    listDiv.innerHTML = "<div class='card'>반경 500m 이내 결과가 없습니다. 지도에서 내 위치를 조정하거나 주변 편의점 바로 조회를 다시 시도하세요.</div>";
                    return;
                }

                let visualStoreCount = 0;

                // 백엔드가 하버사인 정렬 구조로 넘겨준 500m 이내 '전체 매장'을 루프 돌림
                nearbyStores.forEach(store => {
                    const distanceMeters = calculateDistanceMeters(userLat, userLon, store.lat, store.lon);
                    const isRareProduct = selectedProduct && mockRareProducts.some(p => p.id === selectedProduct.id);
                    if (isRareProduct) {
                        let seed = store.name.split("").reduce((acc, char) => acc + char.charCodeAt(0), 0);
                        const rareIndex = mockRareProducts.findIndex(p => p.id === selectedProduct.id);
                        const isAvailableHere = (rareIndex + seed) % 5 === 0 || (rareIndex * seed) % 3 === 1;

                        if (!isAvailableHere) {
                            return; // 특이 상품 매칭 안 되는 점포만 필터링 스킵
                        }
                    }

                    // 💡 [교정 1]: 지도 위 빨간색 편의점 마커를 클릭해도 상세 페이지로 넘어가도록 이벤트를 바인딩합니다.
                    const popupStockText = selectedProduct ? `${selectedProduct.name} 재고 보유중` : "주변 편의점";
                    const markerLatLng = getVisibleMarkerLatLng(store);
                    const marker = L.circleMarker(markerLatLng, {
                        radius: 7,
                        fillColor: "#ff3333", // 편의점은 그대로 빨간색
                        color: "#fff",
                        weight: 1.5,
                        fillOpacity: 1
                    }).addTo(map).bindPopup(`<b>${store.name}</b><br>${popupStockText}<br>내 위치에서 약 ${distanceMeters.toLocaleString()}m<br><br><button onclick="goStoreDetailUI(${store.id})" style="padding:4px 8px; font-size:11px; background:#0984e3; color:white; border:none; border-radius:4px; cursor:pointer;">상품 보기</button>`);

                    // 마커 자체를 클릭했을 때 팝업을 띄우는 것과 동시에 상세페이지로 바로 점프하고 싶다면 아래 주석을 해제하세요.
                    // marker.on('click', function() { goStoreDetailUI(store.id); });

                    storeMarkers.push(marker);
                    visualStoreCount++;

                    // 💡 [교정 2]: 하단 사각형 버튼 리스트의 onclick 함수가 정환님의 4번 부서 함수명인 goStoreDetailUI와 정확히 일치하는지 확인합니다.
                    listDiv.innerHTML += `
                        <button class="store-btn" onclick="goStoreDetailUI(${store.id})" style="width:100%; text-align:left; padding:12px; margin-bottom:8px; background:white; border:1px solid #e1e8ed; border-radius:8px; cursor:pointer;">
                            🏪 <b>${store.name}</b> (가까운 순)<br>
                            <span style="font-size:11px; color:#7f8fa6;">📍 내 위치에서 약 ${distanceMeters.toLocaleString()}m</span>
                        </button>`;
                });

                if (visualStoreCount === 0) {
                    const emptyText = selectedProduct
                        ? `반경 500m 내에 [${selectedProduct.name}] 재고를 보유한 매장이 없습니다. 다른 상품을 검색하거나 내 위치를 조정하세요.`
                        : "반경 500m 이내에 편의점 인프라 데이터가 존재하지 않습니다.";
                    listDiv.innerHTML = `<div class='card' style='color:#e84118; font-weight:bold;'>${emptyText}</div>`;
                }
            })
            .catch(err => {
                console.error(err);
                if (!productId) {
                    loadNearbyStoresFromCsv();
                } else {
                    document.getElementById("nearby-stores-list").innerHTML = "<div class='card' style='color:red;'>🚨 백엔드 서버와 연결되지 않았습니다. 서버 실행 후 다시 시도하세요.</div>";
                }
            });
    }

    function loadNearbyStoresFromCsv() {
        fetch("stores.csv")
            .then(res => res.text())
            .then(csvText => {
                const lines = csvText.split(/\r?\n/).slice(1).filter(Boolean);
                const stores = lines.map((line, index) => {
                    const columns = line.split(/,(?=(?:[^"]*"[^"]*")*[^"]*$)/);
                    const lon = Number(columns[columns.length - 2]?.replace(/"/g, "").trim());
                    const lat = Number(columns[columns.length - 1]?.replace(/"/g, "").trim());
                    const name = [columns[1], columns[2]]
                        .filter(Boolean)
                        .map(value => value.replace(/"/g, "").trim())
                        .filter(Boolean)
                        .join(" ");

                    return normalizeStoreCoordinates({ id: index + 1, name: name || "편의점", lat, lon });
                }).filter(store => !Number.isNaN(store.lat) && !Number.isNaN(store.lon));

                nearbyStores = stores
                    .map(store => ({
                        ...store,
                        distance: calculateDistanceMeters(userLat, userLon, store.lat, store.lon)
                    }))
                    .filter(store => store.distance <= 500)
                    .sort((a, b) => a.distance - b.distance);

                renderNearbyStoreList(nearbyStores);
            })
            .catch(() => {
                document.getElementById("nearby-stores-list").innerHTML = "<div class='card' style='color:red;'>🚨 백엔드와 CSV 데이터를 모두 불러오지 못했습니다.</div>";
            });
    }

    function renderNearbyStoreList(stores) {
        const listDiv = document.getElementById("nearby-stores-list");
        listDiv.innerHTML = "";

        storeMarkers.forEach(m => map.removeLayer(m));
        storeMarkers = [];
        markerCoordinateUsage = {};

        if (!stores || stores.length === 0) {
            listDiv.innerHTML = "<div class='card'>반경 500m 이내에 편의점 인프라 데이터가 존재하지 않습니다. 지도에서 내 위치를 다시 선택해보세요.</div>";
            return;
        }

        stores.forEach(store => {
            const distanceMeters = store.distance || calculateDistanceMeters(userLat, userLon, store.lat, store.lon);
            const markerLatLng = getVisibleMarkerLatLng(store);
            const marker = L.circleMarker(markerLatLng, {
                radius: 7,
                fillColor: "#ff3333",
                color: "#fff",
                weight: 1.5,
                fillOpacity: 1
            }).addTo(map).bindPopup(`<b>${store.name}</b><br>주변 편의점<br>내 위치에서 약 ${distanceMeters.toLocaleString()}m<br><br><button onclick="goStoreDetailUI(${store.id})" style="padding:4px 8px; font-size:11px; background:#0984e3; color:white; border:none; border-radius:4px; cursor:pointer;">상품 보기</button>`);

            storeMarkers.push(marker);
            listDiv.innerHTML += `
                <button class="store-btn" onclick="goStoreDetailUI(${store.id})" style="width:100%; text-align:left; padding:12px; margin-bottom:8px; background:white; border:1px solid #e1e8ed; border-radius:8px; cursor:pointer;">
                    🏪 <b>${store.name}</b> (가까운 순)<br>
                    <span style="font-size:11px; color:#7f8fa6;">📍 내 위치에서 약 ${distanceMeters.toLocaleString()}m</span>
                </button>`;
        });
    }

    // 4️⃣ [편의점 UI] 해당 점포 고유의 상품 라인업 렌더링 부서
    async function goStoreDetailUI(storeId) {
        const nextStore = nearbyStores.find(store => store.id === storeId);
        if (!nextStore) {
            appAlert("선택한 매장 정보를 찾을 수 없습니다.");
            return;
        }

        if (selectedStore && selectedStore.id !== nextStore.id && Object.keys(cart).length > 0) {
            const shouldClearCart = await appConfirm("편의점마다 재고가 달라 다른 편의점으로 이동하면 이전 편의점에서 담은 상품이 초기화됩니다. 이동할까요?");
            if (!shouldClearCart) {
                return;
            }
            cart = {};
            draftCart = {};
            checkoutSelection = {};
            clearServerCart();
            updateStickyCartButton();
        }

        selectedStore = nextStore;
        draftCart = cloneCart(cart);
        document.getElementById("detail-store-name").innerText = `🏪 ${selectedStore.name}`;

        // 🔍 상세 페이지 진입 시 검색창 텍스트 초기화
        const searchInput = document.getElementById("store-product-search");
        if(searchInput) searchInput.value = "";
        selectedStoreCategory = "전체";

        selectedStoreStock = {};
        selectedStoreProducts = [];
        document.getElementById("store-products-list").innerHTML = "<div class='card'>현재 편의점 재고를 확인하는 중입니다.</div>";
        await loadSelectedStoreProducts();
        renderStoreProducts();
        switchView("store-detail", "편의점 상품", true, false);
    }

    async function loadSelectedStoreProducts() {
        if (!selectedStore) return;
        try {
            const response = await fetch(`${API_BASE}/api/stores/products?storeId=${selectedStore.id}`);
            const products = await response.json();
            selectedStoreStock = {};
            selectedStoreProducts = (products || []).map(item => {
                const product = {
                    id: item.productId,
                    name: item.name,
                    price: item.price,
                    imageUrl: item.imageUrl || "",
                    category: inferProductCategory(item.name),
                    stockCount: item.stockCount
                };
                selectedStoreStock[product.id] = product.stockCount;
                return product;
            });
        } catch (error) {
            console.error("편의점 상품/재고 조회 실패:", error);
            selectedStoreStock = {};
            selectedStoreProducts = [];
            appAlert("현재 편의점 상품과 재고를 불러오지 못했습니다. 잠시 후 다시 시도하세요.");
        }
    }

    function renderStoreCategoryTabs(products) {
        const tabDiv = document.getElementById("store-category-tabs");
        if (!tabDiv) return;

        const categories = ["전체", ...Array.from(new Set(products.map(prod => prod.category)))];
        tabDiv.innerHTML = categories.map(category => `
            <button class="${selectedStoreCategory === category ? "active" : ""}" onclick="selectStoreCategory('${category}')">${category}</button>
        `).join("");
    }

    function selectStoreCategory(category) {
        selectedStoreCategory = category;
        renderStoreProducts();
    }

    function renderStoreProducts() {
        const listDiv = document.getElementById("store-products-list");
        listDiv.innerHTML = "";

        // 🔍 현재 실시간 검색창에 입력된 단어 파악 (소문자 변환하여 대소문자 방지)
        const searchInput = document.getElementById("store-product-search");
        const keyword = searchInput ? searchInput.value.trim().toLowerCase() : "";

        const storeProducts = selectedStoreProducts;
        renderStoreCategoryTabs(storeProducts);

        storeProducts.forEach(prod => {
            // ✨ [핵심 필터링 가드]: 검색어가 존재할 때, 상품명에 검색어가 포함되어 있지 않으면 그리지 않고 패스(Skip)
            if (keyword && !prod.name.toLowerCase().includes(keyword)) {
                return;
            }
            if (selectedStoreCategory !== "전체" && prod.category !== selectedStoreCategory) {
                return;
            }

            const currentQty = draftCart[prod.id]?.qty || 0;
            const stockCount = selectedStoreStock[prod.id] ?? 0;
            const remainingAfterCart = Math.max(stockCount - currentQty, 0);
            const isRare = mockRareProducts.some(p => p.id === prod.id);
            const itemBadge = isRare ? "✨" : "🏪";
            const isQuantityLimitReached = stockCount > 0 && currentQty >= stockCount;
            const isSoldOut = stockCount <= 0 || isQuantityLimitReached;
            const stockBadgeClass = isSoldOut ? "soldout" : stockCount <= 2 ? "low" : "";
            const stockBadgeText = stockCount <= 0 ? "품절" : isQuantityLimitReached ? "더 담을 수 없음" : stockCount <= 2 ? "재고 임박" : "재고 있음";

            listDiv.innerHTML += `
                <div class="list-item" style="${isRare ? 'background:#fff9db; border:1px solid #fab005;' : ''}">
                    <div class="product-meta">
                        <span>${itemBadge} ${prod.name}</span>
                        <span class="product-price">
                            단가 ${prod.price.toLocaleString()}원
                            / 현재 재고 ${stockCount}개
                            ${currentQty > 0 ? ` / 남은 재고 ${remainingAfterCart}개` : ""}
                            ${currentQty > 0 ? ` / 선택금액 ${(prod.price * currentQty).toLocaleString()}원` : ""}
                        </span>
                        <span class="stock-badge ${stockBadgeClass}">${stockBadgeText}</span>
                    </div>
                    <div class="quantity-control">
                        <span style="font-weight:bold; color:var(--primary); margin-right:8px;">${currentQty}개</span>
                        <button class="qty-btn" style="${isSoldOut ? "background:#b2bec3;" : ""}" onclick="updateQty(${prod.id}, 1)">+</button>
                        <button class="qty-btn" style="background:#e84118;" onclick="updateQty(${prod.id}, -1)">-</button>
                    </div>
                </div>`;
        });
    }

    async function updateQty(productId, change) {
        const product = selectedStoreProducts.find(p => p.id === productId) || mockMasterProducts.find(p => p.id === productId);
        if (!product) return;

        let current = draftCart[productId]?.qty || 0;
        const nextQuantity = Math.max(current + change, 0);
        const stockCount = selectedStoreStock[productId] ?? 0;
        if (change > 0 && nextQuantity > stockCount) {
            appAlert("현재 재고가 부족하여 장바구니에 담을 수 없습니다.");
            return;
        }

        if(nextQuantity <= 0) delete draftCart[productId];
        else draftCart[productId] = { product, qty: nextQuantity };

        // 💡 수량이 바뀔 때 다시 호출되더라도, 위의 renderStoreProducts 내 가드가
        // 현재 검색어를 물고 다시 렌더링하므로 검색 상태가 칼같이 유지됩니다.
        renderStoreProducts();
        updateStickyCartButton();
    }

    // 🔍 [input 이벤트 핸들러]: 검색창에 글자를 입력할 때마다 리스트를 즉시 리렌더링
    function filterStoreProducts() {
        renderStoreProducts();
    }

    // 5️⃣ [장바구니 탭 UI] 조회
    async function goCartUI(entryView) {
        if (entryView) cartEntryView = entryView;
        if (entryView && entryView !== "store-detail") {
            await loadCartFromServer(false);
        }
        const listDiv = document.getElementById("cart-items-list");
        const storeContext = document.getElementById("cart-store-context");
        listDiv.innerHTML = "";
        let total = 0;

        const items = Object.values(cart);
        if (storeContext) {
            if (items.length === 0) {
                storeContext.innerText = "장바구니가 비어 있습니다.";
            } else if (selectedStore) {
                storeContext.innerText = `현재 장바구니 편의점: ${selectedStore.name}`;
            } else {
                storeContext.innerText = "현재 장바구니 편의점 정보를 확인할 수 없습니다.";
            }
        }

        if(items.length === 0) {
            listDiv.innerHTML = "<div class='card' style='text-align:center;'>장바구니에 담긴 물품이 없습니다.</div>";
        } else {
            const categories = ["전체", ...Array.from(new Set(items.map(item => item.product.category)))];
            listDiv.innerHTML += `
                <div class="category-tabs">
                    ${categories.map(category => `<button class="${selectedCartCategory === category ? "active" : ""}" onclick="selectCartCategory('${category}')">${category}</button>`).join("")}
                </div>
                <div class="cart-actions">
                    <button onclick="selectVisibleCartItems(true)">보이는 품목 선택</button>
                    <button onclick="selectVisibleCartItems(false)">보이는 품목 해제</button>
                </div>`;

            items.forEach(item => {
                if (selectedCartCategory !== "전체" && item.product.category !== selectedCartCategory) {
                    return;
                }
                const qty = item.qty;
                const prod = item.product;
                const price = qty * prod.price;
                const isChecked = checkoutSelection[prod.id] !== false;
                listDiv.innerHTML += `
                    <div class="list-item">
                        <label class="cart-select-row">
                            <input type="checkbox" ${isChecked ? "checked" : ""} onchange="toggleCartItem(${prod.id}, this.checked)">
                            <span>🛍️ ${prod.name} (${qty}개)</span>
                        </label>
                        <span>${price.toLocaleString()}원</span>
                    </div>`;
            });
        }
        total = getSelectedCartItems().reduce((sum, item) => sum + item.product.price * item.qty, 0);
        document.getElementById("cart-total-price").innerText = total.toLocaleString();
        switchView("cart", "장바구니 내역", true, false);
    }

    function selectCartCategory(category) {
        selectedCartCategory = category;
        goCartUI();
    }

    function toggleCartItem(productId, checked) {
        checkoutSelection[productId] = checked;
        goCartUI();
    }

    function selectVisibleCartItems(checked) {
        Object.values(cart).forEach(item => {
            if (selectedCartCategory === "전체" || item.product.category === selectedCartCategory) {
                checkoutSelection[item.product.id] = checked;
            }
        });
        goCartUI();
    }

    // 6️⃣ [결제 탭 UI] 및 7️⃣ [주문내역 로그 스택]
    function goCheckoutUI() {
        if(Object.keys(cart).length === 0) { appAlert("담긴 상품이 없습니다."); return; }
        if(getSelectedCartItems().length === 0) { appAlert("결제할 상품을 선택하세요."); return; }
        if(!selectedStore) { appAlert("선택된 매장이 없습니다."); return; }
        switchView("checkout", "결제 단계", true, false);
    }

    function getSelectedCartItems() {
        return Object.values(cart).filter(item => checkoutSelection[item.product.id] !== false);
    }

    async function executePayment() {
        // 1. 현재 화면에서 선택된 결제 수단 가져오기
        const selectedRadio = document.querySelector('input[name="pay-method"]:checked');
        const paymentMethod = selectedRadio ? selectedRadio.value : "KAKAOPAY";

        // 🚨 [핵심 교정]: 자바스크립트 전역 변수인 cart 객체가 비어있는지 프론트에서도 1차 검증
        if (Object.keys(cart).length === 0) {
            appAlert("장바구니에 담긴 상품이 없습니다.");
            return;
        }
        const selectedItems = getSelectedCartItems();
        if (selectedItems.length === 0) {
            appAlert("결제할 상품을 선택하세요.");
            return;
        }

        // 💡 [정석 데이터 직렬화]: 결제 수단과 현재 장바구니 객체(JSON)를 폼 데이터 포맷으로 조립합니다.
        if (!selectedStore) {
            appAlert("선택된 매장 정보가 없습니다.");
            return;
        }

        const itemsPayload = selectedItems
            .map(item => `${item.product.id}:${item.qty}`)
            .join(",");
        const requestBody = `pay-method=${encodeURIComponent(paymentMethod)}&userId=${currentUserId}&storeId=${selectedStore.id}&items=${encodeURIComponent(itemsPayload)}`;

        // 백엔드 복수형 라우터(/api/orders)로 데이터 전송
        fetch(`${API_BASE}/api/orders`, {
            method: 'POST',
            headers: {
                "Content-Type": "application/x-www-form-urlencoded; charset=utf-8"
            },
            body: requestBody // 💡 이제 결제 수단과 장바구니 알맹이가 함께 날아갑니다.
        })
        .then(res => {
            if (!res.ok) {
                throw new Error(`HTTP 에러 발생! 상태코드: ${res.status}`);
            }
            return res.json();
        })
        .then(async data => {
            if (data.status === "FAIL") {
                appAlert(`결제 실패: ${data.message}`);
                return;
            }

            // 💳 1. 결제 완료 알림창 띄우기
            // 📝 2. 주문 내역 로그 스택 추가
                const newLog = {
                    id: data.orderId,
                    time: new Date().toLocaleTimeString(),
                    store: selectedStore.name,
                    items: selectedItems.reduce((acc, item) => {
                        acc[item.product.id] = item;
                        return acc;
                    }, {}),
                    barcode: data.barcode,
                    status: "PENDING"
                };
                orderHistory.unshift(newLog);
                startOrderStatusPolling();
                showOrderComplete(data, selectedStore, selectedItems);

            // 🛒 3. 결제한 품목만 장바구니에서 제거하고 메인 UI 지도 복귀
            selectedItems.forEach(item => {
                delete cart[item.product.id];
                delete checkoutSelection[item.product.id];
            });
            syncCurrentCartSnapshotToServer();
            updateStickyCartButton();
        })
        .catch(err => {
            console.error("결제 통신 중 치명적 오류 발생:", err);
            appAlert("백엔드 서버와 통신에 실패했습니다.");
        });
    }

    function showOrderComplete(data, store, selectedItems) {
        const totalAmount = selectedItems.reduce((sum, item) => sum + item.product.price * item.qty, 0);
        const itemSummary = selectedItems
            .map(item => `${item.product.name} ${item.qty}개`)
            .join(", ");
        const pickupDeadline = new Date(Date.now() + 60 * 1000).toLocaleTimeString();
        const summary = document.getElementById("order-complete-summary");
        summary.innerHTML = `
            <div><b>주문번호</b>: ${data.orderId}</div>
            <div><b>픽업 바코드</b>: ${data.barcode}</div>
            <div><b>매장</b>: ${store.name}</div>
            <div><b>상품</b>: ${itemSummary}</div>
            <div><b>결제금액</b>: ${totalAmount.toLocaleString()}원</div>
            <div><b>수령 제한</b>: ${pickupDeadline}까지</div>
        `;
        switchView("order-complete", "주문 완료", true, false);
    }

    function goOrderListUI(shouldRefreshFromServer = true) {
        if (shouldRefreshFromServer) {
            loadOrdersFromServer();
        }
        const logDiv = document.getElementById("order-logs-stack");
        logDiv.innerHTML = "";
        renderOrderFilterTabs();
        const refreshStatus = document.getElementById("order-refresh-status");
        if (refreshStatus) {
            refreshStatus.innerText = lastOrderStatusUpdatedAt
                ? `주문 상태 자동 확인 중 · 마지막 갱신 ${lastOrderStatusUpdatedAt}`
                : "주문 상태 자동 확인 중";
        }

        const filteredHistory = orderHistory.filter(log => selectedOrderFilter === "ALL" || log.status === selectedOrderFilter);

        if (filteredHistory.length === 0) {
            logDiv.innerHTML = "<div class='card' style='text-align:center;'>최근 주문 로그가 존재하지 않습니다.</div>";
            switchView("orders", "주문 내역 로그", true, false);
        } else {
            // 🌟 브라우저에 저장된 주문들을 순회하며 백엔드에 실시간 상태를 물어봅니다.
            filteredHistory.forEach(log => {
                let itemsStr = Object.values(log.items)
                    .map(item => `${item.product.name} ${item.qty}개 / ${(item.product.price * item.qty).toLocaleString()}원`)
                    .join(", ");
                let orderTotal = Object.values(log.items)
                    .reduce((sum, item) => sum + item.product.price * item.qty, 0);

                // 1. 임시로 카드 틀을 먼저 그려둡니다. (ID를 고유하게 지정)
                const cardId = `order-card-${log.barcode}`;
                const shouldHideBarcode = log.status === "CANCELED" || log.status === "PICKED_UP";
                const shouldHidePickup = log.status === "CANCELED" || log.status === "PICKED_UP";
                const initialStatusText = log.status === "PICKED_UP"
                    ? "✅ 수령 완료"
                    : log.status === "CANCELED"
                        ? "❌ 주문 자동 취소됨"
                        : `🕒 ${log.time} 결제완료`;
                logDiv.innerHTML += `
                    <div id="${cardId}" class="card" style="border-left: 5px solid #6c5ce7; margin-bottom: 10px;">
                        <div id="status-${cardId}" style="font-size:11px; color:#7f8fa6;">${initialStatusText}</div>
                        <div style="font-weight:bold; margin:4px 0;">🏪 점포: ${log.store}</div>
                        <div style="font-size:13px; color:var(--dark);">내역: ${itemsStr}</div>
                        <div style="font-size:13px; color:#e84118; font-weight:bold; margin-top:4px;">총 결제금액: ${orderTotal.toLocaleString()}원</div>
                        <button id="barcode-${cardId}" onclick="showBarcode('${log.barcode}')" style="width:100%; margin-top:8px; background:#2d3436; ${shouldHideBarcode ? "display:none;" : ""}">바코드 확인</button>
                        <div id="notice-${cardId}" style="margin-top: 8px; font-size: 12px;"></div>
                        <button id="pickup-${cardId}" class="pickup-btn" onclick="pickupOrder(${log.id}, '${cardId}')" style="${shouldHidePickup ? "display:none;" : ""}">물건 수령 완료</button>
                    </div>`;

                // 2. ⚡ 백엔드에 이 주문의 실제 최신 상태를 조회합니다. (정환님이 만든 API 주소)
                // 백엔드가 넘겨주는 주문ID(orderId)가 없다면 바코드나 가상ID로 매핑해서 찌릅니다.
                fetch(`${API_BASE}/api/orders/status?orderId=${log.id}`)
                    .then(res => res.json())
                    .then(data => {
                        // 3. 만약 백엔드 스케줄러 일꾼이 이 주문을 CANCELED(취소)로 바꿨다면!
                        if (data.status === "CANCELED") {
                            log.status = "CANCELED";
                            // 시간 표시 영역을 취소 알림으로 변경
                            document.getElementById(`status-${cardId}`).innerHTML =
                                `<span style="color: #e74c3c; font-weight: bold;">❌ 주문 자동 취소됨 (${data.orderTime})</span>`;

                            // 정환님이 요청하신 핵심 안내 문구 동적 삽입
                            document.getElementById(`notice-${cardId}`).innerHTML =
                                `<div style="background: #fff5f5; color: #e74c3c; padding: 8px; border-radius: 4px; font-weight: bold; border: 1px solid #fab1a0; text-align: center; margin-top: 5px;">
                                    🚨 1분간 픽업하지 않아 자동 환불되었습니다.
                                 </div>`;
                            const pickupBtn = document.getElementById(`pickup-${cardId}`);
                            if (pickupBtn) pickupBtn.style.display = "none";
                            const barcodeBtn = document.getElementById(`barcode-${cardId}`);
                            if (barcodeBtn) barcodeBtn.style.display = "none";
                        } else if (data.status === "PICKED_UP") {
                            log.status = "PICKED_UP";
                            document.getElementById(`status-${cardId}`).innerHTML =
                                `<span style="color: #00b894; font-weight: bold;">✅ 수령 완료 (${data.orderTime})</span>`;
                            const pickupBtn = document.getElementById(`pickup-${cardId}`);
                            if (pickupBtn) pickupBtn.style.display = "none";
                            const barcodeBtn = document.getElementById(`barcode-${cardId}`);
                            if (barcodeBtn) barcodeBtn.style.display = "none";
                        }
                    })
                    .catch(err => console.error("주문 상태 조회 실패:", err));
            });

            switchView("orders", "주문 내역 로그", true, false);
        }
        startOrderStatusPolling();
    }

    function renderOrderFilterTabs() {
        const tabDiv = document.getElementById("order-filter-tabs");
        if (!tabDiv) return;
        const filters = [
            ["ALL", "전체"],
            ["PENDING", "대기중"],
            ["PICKED_UP", "수령완료"],
            ["CANCELED", "취소됨"]
        ];
        tabDiv.innerHTML = filters.map(([value, label]) => `
            <button class="${selectedOrderFilter === value ? "active" : ""}" onclick="selectOrderFilter('${value}')">${label}</button>
        `).join("");
    }

    function selectOrderFilter(filter) {
        selectedOrderFilter = filter;
        goOrderListUI(false);
    }

    function startOrderStatusPolling() {
        if (orderStatusTimer) return;
        orderStatusTimer = setInterval(refreshOrderStatuses, 5000);
    }

    function refreshOrderStatuses() {
        const pendingOrders = orderHistory.filter(log => log.status === "PENDING");
        if (pendingOrders.length === 0) return;

        let changed = false;
        let completed = 0;
        pendingOrders.forEach(log => {
            fetch(`${API_BASE}/api/orders/status?orderId=${log.id}`)
                .then(res => res.json())
                .then(data => {
                    if (data.status && data.status !== log.status) {
                        log.status = data.status;
                        changed = true;
                    }
                })
                .catch(err => console.error("주문 상태 자동 갱신 실패:", err))
                .finally(() => {
                    completed++;
                    if (completed === pendingOrders.length && changed && currentView === "orders") {
                        goOrderListUI();
                    }
                    if (completed === pendingOrders.length) {
                        lastOrderStatusUpdatedAt = new Date().toLocaleTimeString();
                        const refreshStatus = document.getElementById("order-refresh-status");
                        if (refreshStatus) {
                            refreshStatus.innerText = `주문 상태 자동 확인 중 · 마지막 갱신 ${lastOrderStatusUpdatedAt}`;
                        }
                    }
                });
        });
    }

    function pickupOrder(orderId, cardId) {
        fetch(`${API_BASE}/api/orders/pickup?orderId=${orderId}`, { method: "POST" })
            .then(res => res.json())
            .then(data => {
                if (data.status === "SUCCESS") {
                    const pickedOrder = orderHistory.find(log => log.id === orderId);
                    if (pickedOrder) pickedOrder.status = "PICKED_UP";
                    document.getElementById(`status-${cardId}`).innerHTML =
                        `<span style="color: #00b894; font-weight: bold;">✅ 수령 완료</span>`;
                    const notice = document.getElementById(`notice-${cardId}`);
                    if (notice) {
                        notice.innerHTML = `<div style="background:#ecfff8; color:#00866a; padding:8px; border-radius:4px; font-weight:bold; text-align:center;">물건 수령이 완료되었습니다.</div>`;
                    }
                    const pickupBtn = document.getElementById(`pickup-${cardId}`);
                    if (pickupBtn) pickupBtn.style.display = "none";
                    const barcodeBtn = document.getElementById(`barcode-${cardId}`);
                    if (barcodeBtn) barcodeBtn.style.display = "none";
                    if (currentView === "barcode") {
                        goOrderListUI(false);
                    }
                } else {
                    appAlert(data.message || "수령 처리에 실패했습니다.");
                }
            })
            .catch(err => {
                console.error("수령 처리 실패:", err);
                appAlert("백엔드 서버와 통신에 실패했습니다.");
            });
    }

    function showBarcode(barcode) {
        const order = orderHistory.find(log => log.barcode === barcode);
        if (order && order.status === "CANCELED") {
            appAlert("자동 취소된 주문은 바코드를 확인할 수 없습니다.");
            return;
        }
        if (order && order.status === "PICKED_UP") {
            appAlert("이미 수령 완료된 주문은 바코드를 확인할 수 없습니다.");
            return;
        }

        if (order) {
            fetch(`${API_BASE}/api/orders/status?orderId=${order.id}`)
                .then(res => res.json())
                .then(data => {
                    if (data.status === "CANCELED") {
                        order.status = "CANCELED";
                        appAlert("자동 취소된 주문은 바코드를 확인할 수 없습니다.");
                        if (currentView === "orders") goOrderListUI();
                        return;
                    }
                    if (data.status === "PICKED_UP") {
                        order.status = "PICKED_UP";
                        appAlert("이미 수령 완료된 주문은 바코드를 확인할 수 없습니다.");
                        if (currentView === "orders") goOrderListUI();
                        return;
                    }
                    renderBarcodePattern(barcode);
                })
                .catch(() => renderBarcodePattern(barcode));
            return;
        }

        renderBarcodePattern(barcode);
    }

    function renderBarcodePattern(barcode) {
        const order = orderHistory.find(log => log.barcode === barcode);
        if (order) {
            const itemsStr = Object.values(order.items).map(item => `${item.product.name} ${item.qty}개`).join(", ");
            document.getElementById("barcode-order-info").innerText =
                `${order.store}\n${order.time} 주문\n${itemsStr}`;
        }
        const expandedCode = `${barcode}${Date.now()}${barcode}`.repeat(3);
        const bars = expandedCode.split("").map((char, index) => {
            const width = 1 + (char.charCodeAt(0) + index) % 4;
            const margin = index % 7 === 0 ? 3 : 1;
            const height = index % 11 === 0 ? 134 : 142;
            return `<span style="display:inline-block;width:${width}px;height:${height}px;background:#111;margin-right:${margin}px;"></span>`;
        }).join("");

        document.getElementById("barcode-strip").innerHTML = bars;
        switchView("barcode", "픽업 바코드", true, false);
    }
