/**
 * Validation & Boutique UI Components (Date Picker + Custom Select Dropdown)
 * Mo hinh 2 - Xu ly phia Client, Server (Servlet) van kiem tra lai truoc khi ghi DB.
 */
function validateDateRange(checkInId, checkOutId, errorBoxId) {
    var checkInEl = document.getElementById(checkInId);
    var checkOutEl = document.getElementById(checkOutId);
    var errEl = errorBoxId ? document.getElementById(errorBoxId) : null;

    if (!checkInEl || !checkOutEl) {
        return true;
    }

    var checkIn = checkInEl.value;
    var checkOut = checkOutEl.value;
    if (!checkIn || !checkOut) {
        return true;
    }

    if (new Date(checkOut) <= new Date(checkIn)) {
        var msg = "Ngày trả phòng phải sau ngày nhận phòng.";
        if (errEl) {
            errEl.textContent = msg;
            errEl.style.display = "block";
        } else {
            alert(msg);
        }
        return false;
    }

    if (errEl) {
        errEl.style.display = "none";
    }
    return true;
}

function formatVND(amount) {
    var num = Number(amount) || 0;
    return num.toLocaleString("vi-VN") + " VNĐ";
}

function openModal(modalId) {
    var el = document.getElementById(modalId);
    if (el) el.classList.add("open");
}

function closeModal(modalId) {
    var el = document.getElementById(modalId);
    if (el) el.classList.remove("open");
}

function toggleAdminSidebar() {
    var shell = document.getElementById("adminShell");
    if (!shell) return;
    if (window.innerWidth <= 960) {
        shell.classList.toggle("sidebar-mobile-open");
    } else {
        var collapsed = shell.classList.toggle("sidebar-collapsed");
        try {
            localStorage.setItem("aurore_sidebar_collapsed", collapsed ? "1" : "0");
        } catch (e) {}
    }
}

function toggleUserMenu(menuId, e) {
    if (e) e.stopPropagation();
    var wrap = document.getElementById(menuId);
    if (!wrap) return;
    var willOpen = !wrap.classList.contains("open");
    document.querySelectorAll(".user-menu-wrap.open").forEach(function (el) {
        el.classList.remove("open");
    });
    if (willOpen) {
        wrap.classList.add("open");
    }
}

/* ---------------- BOUTIQUE UI: CUSTOM SELECT & CALENDAR ---------------- */
(function () {
    var WEEKDAYS = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"];

    function pad2(n) {
        return n < 10 ? "0" + n : "" + n;
    }

    function toIsoDate(d) {
        return d.getFullYear() + "-" + pad2(d.getMonth() + 1) + "-" + pad2(d.getDate());
    }

    function parseIsoDate(str) {
        if (!str) return null;
        var parts = str.split("-");
        if (parts.length !== 3) return null;
        return new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    }

    function formatBoutiqueDate(str) {
        var d = parseIsoDate(str);
        if (!d || isNaN(d.getTime())) return "Chọn ngày";
        return pad2(d.getDate()) + " Th" + (d.getMonth() + 1) + ", " + d.getFullYear();
    }

    function closeAllPopovers(exceptEl) {
        document.querySelectorAll(".bt-calendar-popover.open").forEach(function (el) {
            if (el !== exceptEl) el.classList.remove("open");
        });
        document.querySelectorAll(".bt-select-wrap.open").forEach(function (el) {
            if (el !== exceptEl) el.classList.remove("open");
        });
        document.querySelectorAll(".user-menu-wrap.open").forEach(function (el) {
            if (el !== exceptEl) el.classList.remove("open");
        });
    }

    function initBoutiqueSelects() {
        document.querySelectorAll("select.boutique-select").forEach(function (select) {
            if (select.dataset.btEnhanced) return;
            select.dataset.btEnhanced = "1";

            var wrap = document.createElement("div");
            wrap.className = "bt-select-wrap";
            if (select.style.minWidth) wrap.style.minWidth = select.style.minWidth;

            select.parentNode.insertBefore(wrap, select);
            wrap.appendChild(select);
            select.classList.add("bt-select-native");

            var trigger = document.createElement("button");
            trigger.type = "button";
            trigger.className = "bt-select-trigger";

            var labelSpan = document.createElement("span");
            var selectedOpt = select.options[select.selectedIndex];
            labelSpan.textContent = selectedOpt ? selectedOpt.text : "";

            trigger.innerHTML = "";
            trigger.appendChild(labelSpan);
            trigger.insertAdjacentHTML("beforeend",
                '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">' +
                '<polyline points="6 9 12 15 18 9"></polyline></svg>');

            var menu = document.createElement("div");
            menu.className = "bt-select-menu";

            function buildOptions() {
                menu.innerHTML = "";
                Array.prototype.forEach.call(select.options, function (opt, idx) {
                    var item = document.createElement("button");
                    item.type = "button";
                    item.className = "bt-select-option" + (idx === select.selectedIndex ? " selected" : "");

                    var textSpan = document.createElement("span");
                    textSpan.textContent = opt.text;
                    item.appendChild(textSpan);

                    if (idx === select.selectedIndex) {
                        item.insertAdjacentHTML("beforeend", '<span style="font-size:12px;">&#10003;</span>');
                    }

                    item.addEventListener("click", function (e) {
                        e.stopPropagation();
                        select.selectedIndex = idx;
                        labelSpan.textContent = opt.text;
                        buildOptions();
                        wrap.classList.remove("open");
                        select.dispatchEvent(new Event("change", { bubbles: true }));
                    });
                    menu.appendChild(item);
                });
            }

            buildOptions();

            trigger.addEventListener("click", function (e) {
                e.stopPropagation();
                var willOpen = !wrap.classList.contains("open");
                closeAllPopovers(wrap);
                if (willOpen) wrap.classList.add("open");
            });

            wrap.appendChild(trigger);
            wrap.appendChild(menu);
        });
    }

    function initBoutiqueCalendars() {
        var triggers = document.querySelectorAll("[data-bt-date-input]");
        if (!triggers.length) return;

        var today = new Date();
        today.setHours(0, 0, 0, 0);

        var allPickers = [];

        triggers.forEach(function (trigger) {
            var inputId = trigger.getAttribute("data-bt-date-input");
            var pairId = trigger.getAttribute("data-bt-pair-input");
            var role = trigger.getAttribute("data-bt-date-role") || "start";
            var inputEl = document.getElementById(inputId);
            if (!inputEl) return;

            var labelEl = trigger.querySelector(".bt-date-label");
            var popover = document.createElement("div");
            popover.className = "bt-calendar-popover";
            trigger.parentNode.appendChild(popover);

            var currentDate = parseIsoDate(inputEl.value) || new Date(today);
            var viewYear = currentDate.getFullYear();
            var viewMonth = currentDate.getMonth();

            function syncLabel() {
                if (labelEl) {
                    labelEl.textContent = formatBoutiqueDate(inputEl.value);
                }
            }

            function renderCalendar() {
                var selected = parseIsoDate(inputEl.value);
                var pairEl = pairId ? document.getElementById(pairId) : null;
                var pairDate = pairEl ? parseIsoDate(pairEl.value) : null;

                var startRange = role === "start" ? selected : pairDate;
                var endRange = role === "start" ? pairDate : selected;

                var firstDay = new Date(viewYear, viewMonth, 1);
                var startOffset = (firstDay.getDay() + 6) % 7; // Monday = 0
                var daysInMonth = new Date(viewYear, viewMonth + 1, 0).getDate();

                popover.innerHTML = "";

                var header = document.createElement("div");
                header.className = "bt-cal-header";
                header.innerHTML =
                    '<div class="bt-cal-title">Tháng ' + (viewMonth + 1) + ', ' + viewYear + '</div>' +
                    '<div class="bt-cal-nav">' +
                    '<button type="button" data-nav="-1" aria-label="Tháng trước">&lsaquo;</button>' +
                    '<button type="button" data-nav="1" aria-label="Tháng sau">&rsaquo;</button>' +
                    '</div>';

                header.querySelectorAll("button").forEach(function (btn) {
                    btn.addEventListener("click", function (e) {
                        e.stopPropagation();
                        var delta = Number(btn.getAttribute("data-nav"));
                        viewMonth += delta;
                        if (viewMonth < 0) { viewMonth = 11; viewYear--; }
                        if (viewMonth > 11) { viewMonth = 0; viewYear++; }
                        renderCalendar();
                    });
                });
                popover.appendChild(header);

                var weekdaysRow = document.createElement("div");
                weekdaysRow.className = "bt-cal-weekdays";
                WEEKDAYS.forEach(function (w) {
                    var s = document.createElement("span");
                    s.textContent = w;
                    weekdaysRow.appendChild(s);
                });
                popover.appendChild(weekdaysRow);

                var grid = document.createElement("div");
                grid.className = "bt-cal-grid";

                for (var i = 0; i < startOffset; i++) {
                    var empty = document.createElement("span");
                    grid.appendChild(empty);
                }

                for (var day = 1; day <= daysInMonth; day++) {
                    (function (dNum) {
                        var cellDate = new Date(viewYear, viewMonth, dNum);
                        cellDate.setHours(0, 0, 0, 0);
                        var cellIso = toIsoDate(cellDate);

                        var btn = document.createElement("button");
                        btn.type = "button";
                        btn.className = "bt-cal-day";
                        btn.textContent = dNum;

                        var minDate = new Date(today);
                        if (role === "end" && startRange) {
                            minDate = new Date(startRange);
                            minDate.setDate(minDate.getDate() + 1);
                        }
                        if (cellDate < minDate) {
                            btn.disabled = true;
                        }
                        if (cellDate.getTime() === today.getTime()) {
                            btn.classList.add("today");
                        }
                        if (selected && cellIso === toIsoDate(selected)) {
                            btn.classList.add("selected");
                        } else if (startRange && endRange && cellDate > startRange && cellDate < endRange) {
                            btn.classList.add("in-range");
                        }

                        btn.addEventListener("click", function (e) {
                            e.stopPropagation();
                            inputEl.value = cellIso;
                            syncLabel();

                            if (role === "start" && pairEl) {
                                var curOut = parseIsoDate(pairEl.value);
                                if (!curOut || curOut <= cellDate) {
                                    var nextDay = new Date(cellDate);
                                    nextDay.setDate(nextDay.getDate() + 1);
                                    pairEl.value = toIsoDate(nextDay);
                                }
                            }

                            allPickers.forEach(function (p) { p.refresh(); });
                            popover.classList.remove("open");
                        });

                        grid.appendChild(btn);
                    })(day);
                }
                popover.appendChild(grid);

                var footer = document.createElement("div");
                footer.className = "bt-cal-footer";
                var todayBtn = document.createElement("button");
                todayBtn.type = "button";
                todayBtn.className = "bt-cal-link";
                todayBtn.textContent = "Tháng hiện tại";
                todayBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    viewYear = today.getFullYear();
                    viewMonth = today.getMonth();
                    renderCalendar();
                });

                var closeBtn = document.createElement("button");
                closeBtn.type = "button";
                closeBtn.className = "bt-cal-link";
                closeBtn.textContent = "Đóng";
                closeBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    popover.classList.remove("open");
                });

                footer.appendChild(todayBtn);
                footer.appendChild(closeBtn);
                popover.appendChild(footer);
            }

            syncLabel();
            allPickers.push({ refresh: function () { syncLabel(); if (popover.classList.contains("open")) renderCalendar(); } });

            trigger.addEventListener("click", function (e) {
                e.stopPropagation();
                var willOpen = !popover.classList.contains("open");
                closeAllPopovers(popover);
                if (willOpen) {
                    var sel = parseIsoDate(inputEl.value);
                    if (sel) {
                        viewYear = sel.getFullYear();
                        viewMonth = sel.getMonth();
                    }
                    renderCalendar();
                    popover.classList.add("open");
                }
            });

            popover.addEventListener("click", function (e) {
                e.stopPropagation();
            });
        });
    }

    function syncHashNavActive() {
        var homeLink = document.querySelector('.nav-center a[data-nav-key="home"]');
        var aboutLink = document.querySelector('.nav-center a[data-nav-key="about"]');
        if (!homeLink || !aboutLink) return;

        if (window.location.hash === "#about") {
            homeLink.classList.remove("active");
            aboutLink.classList.add("active");
        } else if (window.location.pathname.endsWith("/home") || window.location.pathname.endsWith("/")) {
            aboutLink.classList.remove("active");
            homeLink.classList.add("active");
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        initBoutiqueSelects();
        initBoutiqueCalendars();
        syncHashNavActive();
    });

    window.addEventListener("hashchange", syncHashNavActive);

    document.addEventListener("click", function () {
        closeAllPopovers(null);
    });

    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            closeAllPopovers(null);
        }
    });
})();
