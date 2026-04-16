// Read showId from URL
const params = new URLSearchParams(window.location.search);
const showId = params.get("showId");

// DOM elements
const seatsContainer = document.getElementById("seatsContainer");
const selectedSeats = new Set();

// Load seats AFTER DOM is ready
document.addEventListener("DOMContentLoaded", loadSeats);

async function loadSeats() {
    try {
        console.log("Loading seats for showId:", showId);
        console.log("seatsContainer:", seatsContainer);

        const response = await fetch(`/api/shows/${showId}`);
        const show = await response.json();

        console.log("Show API Response:", show);

        const seats = show.availableSeats;

        if (!seats || seats.length === 0) {
            seatsContainer.innerHTML = "<p>No seats available</p>";
            return;
        }

        seatsContainer.innerHTML = "";

        seats.forEach(ss => {
            const btn = document.createElement("button");
            btn.innerText = ss.seat.seatNumber;
            btn.className = "seat";

            btn.addEventListener("click", () => toggleSeat(btn, ss.id));

            seatsContainer.appendChild(btn);
        });

    } catch (error) {
        console.error("Error loading seats:", error);
        alert("Failed to load seats");
    }
}

function toggleSeat(button, showSeatId) {
    if (button.classList.contains("selected")) {
        button.classList.remove("selected");
        selectedSeats.delete(showSeatId);
    } else {
        button.classList.add("selected");
        selectedSeats.add(showSeatId);
    }
}

async function confirmBooking() {

    if (selectedSeats.size === 0) {
        alert("Select at least one seat");
        return;
    }

    const userId = localStorage.getItem("userId");

    if (!userId) {
        alert("User not logged in");
        return;
    }

    const payload = {
        showId: Number(showId),
        userId: Number(userId),
        seatIds: Array.from(selectedSeats),
        paymentMethod: "CARD"
    };

    console.log("Booking payload:", payload);

    try {
        const res = await fetch("/api/bookings", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            throw new Error("Booking failed");
        }

        const booking = await res.json();
        window.location.href = `/booking.html?bookingId=${booking.id}`;

    } catch (err) {
        console.error(err);
        alert("Booking failed");
    }
}