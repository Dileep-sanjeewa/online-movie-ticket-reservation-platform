// main.js — Online Movie Ticket Reservation Platform

// ── Seat Selection Logic ─────────────────────────────
const selectedSeats = [];

function toggleSeat(seatEl, seatNo, pricePerSeat) {
    if (seatEl.classList.contains('seat-reserved')) return;

    if (seatEl.classList.contains('seat-selected')) {
        seatEl.classList.remove('seat-selected');
        const idx = selectedSeats.indexOf(seatNo);
        if (idx > -1) selectedSeats.splice(idx, 1);
    } else {
        seatEl.classList.add('seat-selected');
        selectedSeats.push(seatNo);
    }

    updateSeatSummary(pricePerSeat);
}

function updateSeatSummary(pricePerSeat) {
    const countEl  = document.getElementById('selectedCount');
    const totalEl  = document.getElementById('totalAmount');
    const seatsEl  = document.getElementById('selectedSeatsInput');
    const totalInp = document.getElementById('totalAmountInput');

    if (countEl) countEl.textContent = selectedSeats.length;
    if (totalEl) totalEl.textContent = 'LKR ' + (selectedSeats.length * pricePerSeat).toLocaleString();
    if (seatsEl) seatsEl.value = selectedSeats.join(',');
    if (totalInp) totalInp.value = selectedSeats.length * pricePerSeat;
}

// ── Auto-dismiss alerts ──────────────────────────────
document.addEventListener('DOMContentLoaded', function () {
    const alerts = document.querySelectorAll('.alert-success-dark, .alert-error-dark');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s ease';
            alert.style.opacity = '0';
            setTimeout(() => alert.remove(), 500);
        }, 4000);
    });
});

// ── Confirm delete / cancel ──────────────────────────
function confirmAction(message, url) {
    if (confirm(message)) {
        window.location.href = url;
    }
}

// ── Star rating UI ───────────────────────────────────
function initStarRating() {
    const stars = document.querySelectorAll('.star-btn');
    const ratingInput = document.getElementById('ratingInput');
    stars.forEach(function (star) {
        star.addEventListener('click', function () {
            const val = parseInt(star.dataset.value);
            if (ratingInput) ratingInput.value = val;
            stars.forEach((s, i) => {
                s.textContent = i < val ? '★' : '☆';
                s.style.color  = i < val ? '#f5c518' : '#555';
            });
        });
    });
}

document.addEventListener('DOMContentLoaded', initStarRating);
