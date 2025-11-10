/* main.js - Core frontend logic for Agro Equipment Rental */

/* ================== Configuration ================== */
const BASE_URL = "http://localhost:8080/api"; // update if backend hosted elsewhere

/* ================== Toast / Message Helper ================== */
function showMessage(msg, type = "success", duration = 2500) {
  // type: success, danger, warning, info
  const toastEl = document.getElementById("toastMsg");
  const toastText = document.getElementById("toastText");

  if (!toastEl || !toastText) {
    // fallback alert
    console.log(`[${type}] ${msg}`);
    alert(msg);
    return;
  }

  // Set classes
  toastEl.className = `toast align-items-center text-bg-${type} border-0`;
  toastText.textContent = msg;

  const toast = new bootstrap.Toast(toastEl);
  toast.show();

  if (duration > 0) {
    setTimeout(() => toast.hide(), duration);
  }
}

/* ================== Utility Helpers ================== */
function getSavedUser() {
  try {
    return JSON.parse(localStorage.getItem("user") || "null") || null;
  } catch (e) {
    return null;
  }
}
function saveUser(userObj) {
  localStorage.setItem("user", JSON.stringify(userObj));
}
function clearUser() {
  localStorage.removeItem("user");
}

/* ================== Auth: Login & Register ================== */
async function handleLoginForm() {
  const form = document.getElementById("loginForm");
  if (!form) return;

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const role = document.getElementById("role").value;

    if (!email || !password || !role) {
      showMessage("Please fill all fields", "danger");
      return;
    }

    try {
      const res = await fetch(`${BASE_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password, role })
      });

      if (!res.ok) {
        const err = await res.json().catch(() => null);
        showMessage(err?.message || "Invalid credentials", "danger");
        return;
      }

      const data = await res.json();
      // assume backend returns user object + token
      saveUser(data.user || { id: data.id, name: data.name, role: data.role, token: data.token });
      showMessage("Login successful", "success");

      setTimeout(() => {
        if (role === "FARMER") window.location.href = "dashboard-farmer.html";
        else window.location.href = "dashboard-owner.html";
      }, 900);

    } catch (err) {
      console.error(err);
      showMessage("Server error. Try again.", "danger");
    }
  });
}

async function handleRegisterForm() {
  const form = document.getElementById("registerForm");
  if (!form) return;

  form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const address = document.getElementById("address").value.trim();
    const role = document.getElementById("role").value;

    if (!name || !email || !password || !phone || !address || !role) {
      showMessage("Please fill all fields", "danger");
      return;
    }

    try {
      const res = await fetch(`${BASE_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password, phone, address, role })
      });

      if (!res.ok) {
        const err = await res.json().catch(() => null);
        showMessage(err?.message || "Registration failed", "danger");
        return;
      }

      showMessage("Account created successfully!", "success");
      setTimeout(() => window.location.href = "login.html", 900);

    } catch (err) {
      console.error(err);
      showMessage("Server error. Try again.", "danger");
    }
  });
}

/* ================== Equipment Page ================== */
function initEquipmentPage() {
  const equipmentList = document.getElementById("equipmentList");
  if (!equipmentList) return;

  const searchInput = document.getElementById("searchInput");
  const categoryFilter = document.getElementById("categoryFilter");

  let allEquipment = [];

  async function loadEquipment() {
    try {
      const res = await fetch(`${BASE_URL}/equipment`);
      if (!res.ok) throw new Error("Failed to fetch equipment");
      const data = await res.json();
      allEquipment = data || [];
      displayEquipment(allEquipment);
    } catch (err) {
      console.error(err);
      showMessage("Failed to load equipment", "danger");
    }
  }

  function displayEquipment(list) {
    equipmentList.innerHTML = "";
    if (!list.length) {
      equipmentList.innerHTML = `<div class="text-center text-muted">No equipment found.</div>`;
      return;
    }

    list.forEach(eq => {
      const col = document.createElement("div");
      col.className = "col-md-4 col-sm-6 mb-4";
      col.innerHTML = `
        <div class="card h-100 shadow-sm border-0">
          <img src="${eq.imageUrl || 'images/tractor.jpg'}" class="card-img-top" alt="${eq.name}">
          <div class="card-body d-flex flex-column">
            <h5 class="card-title text-success fw-semibold">${eq.name}</h5>
            <p class="card-text mb-1"><strong>Type:</strong> ${eq.type}</p>
            <p class="card-text mb-1"><strong>Rent/Day:</strong> ₹${eq.rentPerDay ?? eq.pricePerDay ?? 'N/A'}</p>
            <p class="card-text mb-2"><strong>Location:</strong> ${eq.location || 'N/A'}</p>
            <p class="small mb-2 ${eq.available ? 'text-success' : 'text-danger'} fw-semibold">${eq.available ? 'Available' : 'Not Available'}</p>
            <div class="mt-auto">
              <button class="btn btn-success w-100" ${!eq.available ? 'disabled' : ''} onclick="bookNow(${eq.id})">Book Now</button>
            </div>
          </div>
        </div>
      `;
      equipmentList.appendChild(col);
    });
  }

  function filterEquipment() {
    const q = (searchInput.value || "").toLowerCase();
    const category = categoryFilter.value;
    const filtered = allEquipment.filter(eq => {
      const matchesQ = (eq.name || "").toLowerCase().includes(q) ||
                       (eq.type || "").toLowerCase().includes(q) ||
                       (eq.location || "").toLowerCase().includes(q);
      const matchesCategory = !category || (eq.type === category);
      return matchesQ && matchesCategory;
    });
    displayEquipment(filtered);
  }

  searchInput.addEventListener("input", filterEquipment);
  categoryFilter.addEventListener("change", filterEquipment);

  loadEquipment();
}

/* global function used in HTML buttons */
window.bookNow = function(equipmentId) {
  const user = getSavedUser();
  if (!user) {
    showMessage("Please login to book equipment", "warning");
    setTimeout(() => window.location.href = "login.html", 700);
    return;
  }
  window.location.href = `booking.html?equipmentId=${equipmentId}`;
};

/* ================== Booking Page ================== */
function initBookingPage() {
  const bookingForm = document.getElementById("bookingForm");
  if (!bookingForm) return;

  const equipmentIdField = document.getElementById("equipmentId");
  const startDate = document.getElementById("startDate");
  const endDate = document.getElementById("endDate");
  const totalCost = document.getElementById("totalCost");
  const bookingTableBody = document.getElementById("bookingTableBody");

  const urlParams = new URLSearchParams(window.location.search);
  const equipmentIdParam = urlParams.get("equipmentId");

  const user = getSavedUser();
  const userId = user?.id;

  // If equipmentId present pre-fill
  if (equipmentIdParam) equipmentIdField.value = equipmentIdParam;

  // Fetch rent per day for selected equipment to compute cost
  let rentPerDay = 0;
  async function fetchEquipmentDetails(eid) {
    if (!eid) return;
    try {
      const res = await fetch(`${BASE_URL}/equipment/${eid}`);
      if (res.ok) {
        const eq = await res.json();
        rentPerDay = eq.rentPerDay ?? eq.pricePerDay ?? 0;
      }
    } catch (err) {
      console.error(err);
    }
  }
  fetchEquipmentDetails(equipmentIdParam);

  function calculateCost() {
    totalCost.value = "";
    if (!startDate.value || !endDate.value || !rentPerDay) return;
    const s = new Date(startDate.value);
    const e = new Date(endDate.value);
    if (isNaN(s.getTime()) || isNaN(e.getTime())) return;
    if (e < s) {
      showMessage("End date must be after start date", "danger");
      return;
    }
    // include both start and end days
    const timeDiff = e.getTime() - s.getTime();
    const days = Math.floor(timeDiff / (1000 * 60 * 60 * 24)) + 1;
    const total = days * rentPerDay;
    totalCost.value = `₹${total}`;
    return total;
  }

  startDate.addEventListener("change", calculateCost);
  endDate.addEventListener("change", calculateCost);

  bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!userId) {
      showMessage("Please login to make a booking", "warning");
      setTimeout(() => window.location.href = "login.html", 600);
      return;
    }

    const equipmentId = equipmentIdField.value;
    const s = startDate.value;
    const ed = endDate.value;
    if (!equipmentId || !s || !ed) {
      showMessage("Please select equipment and dates", "danger");
      return;
    }

    const payload = {
      equipmentId: equipmentId,
      farmerId: userId,
      startDate: s,
      endDate: ed
    };

    try {
      const res = await fetch(`${BASE_URL}/bookings`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });

      if (!res.ok) {
        const err = await res.json().catch(() => null);
        showMessage(err?.message || "Booking failed", "danger");
        return;
      }

      showMessage("Booking confirmed!", "success");
      bookingForm.reset();
      totalCost.value = "";
      loadBookings();
    } catch (err) {
      console.error(err);
      showMessage("Server error. Try again.", "danger");
    }
  });

  async function loadBookings() {
    if (!userId) {
      bookingTableBody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">Please login to view bookings.</td></tr>`;
      return;
    }
    try {
      const res = await fetch(`${BASE_URL}/bookings/user/${userId}`);
      if (!res.ok) throw new Error("Failed to load bookings");
      const bookings = await res.json();
      renderBookingTable(bookings);
    } catch (err) {
      console.error(err);
      showMessage("Failed to load bookings", "danger");
    }
  }

  function renderBookingTable(list) {
    bookingTableBody.innerHTML = "";
    if (!list.length) {
      bookingTableBody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">No bookings yet.</td></tr>`;
      return;
    }
    list.forEach((b, i) => {
      const tr = document.createElement("tr");
      const statusClass = b.status === "CONFIRMED" ? "success" : b.status === "PENDING" ? "warning" : "secondary";
      tr.innerHTML = `
        <td>${i + 1}</td>
        <td>${b.equipmentName || b.equipment?.name || "N/A"}</td>
        <td>${b.startDate} → ${b.endDate}</td>
        <td><span class="badge bg-${statusClass}">${b.status}</span></td>
        <td>
          ${b.status === "PENDING" ? `<button class="btn btn-sm btn-outline-danger" onclick="cancelBooking(${b.id})">Cancel</button>` : ""}
        </td>
      `;
      bookingTableBody.appendChild(tr);
    });
  }

  loadBookings();
}

window.cancelBooking = async function(id) {
  if (!confirm("Cancel this booking?")) return;
  try {
    const res = await fetch(`${BASE_URL}/bookings/${id}`, { method: "DELETE" });
    if (!res.ok) {
      showMessage("Failed to cancel booking", "danger");
      return;
    }
    showMessage("Booking canceled", "success");
    // refresh bookings on page
    setTimeout(() => location.reload(), 700);
  } catch (err) {
    console.error(err);
    showMessage("Server error", "danger");
  }
};

/* ================== Feedback Page ================== */
function initFeedbackPage() {
  const form = document.getElementById("feedbackForm");
  if (!form) return;

  const equipmentSelect = document.getElementById("equipmentSelect");
  const ratingStars = document.getElementById("ratingStars");
  const ratingValue = document.getElementById("ratingValue");
  const comment = document.getElementById("comment");
  const feedbackTableBody = document.getElementById("feedbackTableBody");

  // render clickable stars (5)
  ratingStars.innerHTML = "";
  for (let i = 1; i <= 5; i++) {
    const s = document.createElement("span");
    s.textContent = "★";
    s.style.cursor = "pointer";
    s.dataset.val = i;
    s.style.color = "#ccc";
    s.addEventListener("click", () => {
      ratingValue.value = i;
      highlightStars(i);
    });
    ratingStars.appendChild(s);
  }
  function highlightStars(count) {
    [...ratingStars.children].forEach((st, idx) => {
      st.style.color = idx < count ? "#ffc107" : "#ccc";
    });
  }

  async function loadEquipmentList() {
    try {
      const res = await fetch(`${BASE_URL}/equipment`);
      const list = await res.json();
      equipmentSelect.innerHTML = `<option value="">-- Choose Equipment --</option>`;
      list.forEach(eq => {
        const opt = document.createElement("option");
        opt.value = eq.id;
        opt.textContent = eq.name;
        equipmentSelect.appendChild(opt);
      });
    } catch (err) {
      console.error(err);
      showMessage("Failed to load equipment list", "danger");
    }
  }

  async function loadFeedback(equipmentId) {
    if (!equipmentId) {
      feedbackTableBody.innerHTML = `<tr><td colspan="4" class="text-center text-muted">Select equipment to view feedback.</td></tr>`;
      return;
    }
    try {
      const res = await fetch(`${BASE_URL}/feedback/equipment/${equipmentId}`);
      const data = await res.json();
      renderFeedbackTable(data);
    } catch (err) {
      console.error(err);
      showMessage("Failed to load feedback", "danger");
    }
  }

  function renderFeedbackTable(list) {
    feedbackTableBody.innerHTML = "";
    if (!list || !list.length) {
      feedbackTableBody.innerHTML = `<tr><td colspan="4" class="text-center text-muted">No feedback yet.</td></tr>`;
      return;
    }
    list.forEach(f => {
      const tr = document.createElement("tr");
      const stars = "★".repeat(f.rating) + "☆".repeat(5 - f.rating);
      const date = new Date(f.date || f.createdAt || Date.now()).toLocaleDateString();
      tr.innerHTML = `
        <td>${f.username || f.userName || "Anonymous"}</td>
        <td>${stars}</td>
        <td>${f.comment || ""}</td>
        <td>${date}</td>
      `;
      feedbackTableBody.appendChild(tr);
    });
  }

  equipmentSelect.addEventListener("change", (e) => loadFeedback(e.target.value));

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const equipmentId = equipmentSelect.value;
    const rating = parseInt(ratingValue.value || "0");
    const txt = comment.value.trim();
    const user = getSavedUser();
    if (!equipmentId || !rating || !txt) {
      showMessage("Please fill all fields", "danger");
      return;
    }

    const payload = {
      equipmentId,
      userId: user?.id,
      rating,
      comment: txt
    };

    try {
      const res = await fetch(`${BASE_URL}/feedback`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      if (!res.ok) {
        showMessage("Failed to submit feedback", "danger");
        return;
      }
      showMessage("Feedback submitted!", "success");
      comment.value = "";
      ratingValue.value = 0;
      highlightStars(0);
      loadFeedback(equipmentId);
    } catch (err) {
      console.error(err);
      showMessage("Server error", "danger");
    }
  });

  // initial load
  loadEquipmentList();
}

/* ================== Farmer Dashboard ================== */
async function initFarmerDashboard() {
  const el = document.getElementById("farmerName");
  if (!el) return;

  const user = getSavedUser();
  el.textContent = user?.name || "Farmer";

  const totalBookingsEl = document.getElementById("totalBookings");
  const activeRentalsEl = document.getElementById("activeRentals");
  const feedbackCountEl = document.getElementById("feedbackCount");
  const logoutBtn = document.getElementById("logoutBtn");

  logoutBtn?.addEventListener("click", () => {
    clearUser();
    showMessage("Logged out successfully!", "success");
    setTimeout(() => window.location.href = "login.html", 900);
  });

  try {
    const [bookingsRes, feedbackRes] = await Promise.all([
      fetch(`${BASE_URL}/bookings/user/${user.id}`),
      fetch(`${BASE_URL}/feedback/user/${user.id}`)
    ]);
    const bookings = bookingsRes.ok ? await bookingsRes.json() : [];
    const feedbacks = feedbackRes.ok ? await feedbackRes.json() : [];

    totalBookingsEl.textContent = bookings?.length || 0;
    activeRentalsEl.textContent = (bookings || []).filter(b => b.status === "CONFIRMED").length;
    feedbackCountEl.textContent = (feedbacks || []).length;
  } catch (err) {
    console.error(err);
    showMessage("Failed to load dashboard data", "danger");
  }
}

/* ================== Owner Dashboard ================== */
function initOwnerDashboard() {
  const ownerNameEl = document.getElementById("ownerName");
  if (!ownerNameEl) return;

  const user = getSavedUser();
  ownerNameEl.textContent = user?.name || "Owner";

  const totalEquipmentEl = document.getElementById("totalEquipment");
  const activeRentalsEl = document.getElementById("activeRentals");
  const pendingBookingsEl = document.getElementById("pendingBookings");
  const equipmentTableBody = document.getElementById("equipmentTableBody");
  const addForm = document.getElementById("addEquipmentForm");

  async function loadOwnerData() {
    try {
      const res = await fetch(`${BASE_URL}/equipment/owner/${user.id}`);
      if (!res.ok) throw new Error("Failed to load owner equipment");
      const list = await res.json();
      renderEquipmentTable(list);
      totalEquipmentEl.textContent = list.length;

      // compute rentals and pending (if API returns counts in bookings, otherwise placeholder)
      const allBookingsRes = await fetch(`${BASE_URL}/bookings/owner/${user.id}`).catch(()=>null);
      const allBookings = (allBookingsRes && allBookingsRes.ok) ? await allBookingsRes.json() : [];
      activeRentalsEl.textContent = (allBookings || []).filter(b => b.status === "CONFIRMED").length;
      pendingBookingsEl.textContent = (allBookings || []).filter(b => b.status === "PENDING").length;

    } catch (err) {
      console.error(err);
      showMessage("Failed to load owner data", "danger");
    }
  }

  function renderEquipmentTable(list) {
    equipmentTableBody.innerHTML = "";
    if (!list?.length) {
      equipmentTableBody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">No equipment listed yet.</td></tr>`;
      return;
    }
    list.forEach(eq => {
      const tr = document.createElement("tr");
      tr.innerHTML = `
        <td><img src="${eq.imageUrl || 'images/tractor.jpg'}" alt="${eq.name}" style="height:60px;object-fit:cover;border-radius:8px;"></td>
        <td>${eq.name}</td>
        <td>${eq.type}</td>
        <td>₹${eq.rentPerDay ?? eq.pricePerDay ?? 'N/A'}</td>
        <td>${eq.available ? '<span class="badge bg-success">Available</span>' : '<span class="badge bg-secondary">Not Available</span>'}</td>
        <td>
          <button class="btn btn-sm btn-outline-primary me-2" onclick="editEquipment(${eq.id})">Edit</button>
          <button class="btn btn-sm btn-outline-danger" onclick="deleteEquipment(${eq.id})">Delete</button>
        </td>
      `;
      equipmentTableBody.appendChild(tr);
    });
  }

  // handle add equipment
  if (addForm) {
    addForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      const name = document.getElementById("equipmentName").value.trim();
      const type = document.getElementById("equipmentType").value.trim();
      const price = Number(document.getElementById("equipmentPrice").value);
      const imageInput = document.getElementById("equipmentImage");

      if (!name || !type || !price) {
        showMessage("Please fill all required fields", "danger");
        return;
      }

      try {
        // Use FormData to support file upload
        const fd = new FormData();
        fd.append("name", name);
        fd.append("type", type);
        fd.append("rentPerDay", price);
        fd.append("ownerId", user.id);
        if (imageInput && imageInput.files && imageInput.files[0]) {
          fd.append("image", imageInput.files[0]);
        }

        const res = await fetch(`${BASE_URL}/equipment`, {
          method: "POST",
          // don't set content-type, browser will set multipart/form-data
          body: fd
        });

        if (!res.ok) {
          showMessage("Failed to add equipment", "danger");
          return;
        }

        showMessage("Equipment added!", "success");
        // close modal (if bootstrap modal) and reload data
        const modalEl = document.getElementById("addEquipmentModal");
        if (modalEl) {
          const modal = bootstrap.Modal.getInstance(modalEl);
          modal?.hide();
        }
        addForm.reset();
        setTimeout(loadOwnerData, 600);

      } catch (err) {
        console.error(err);
        showMessage("Server error. Try again.", "danger");
      }
    });
  }

  loadOwnerData();
}

// global edit/delete functions for owner table
window.editEquipment = function(id) {
  // for brevity: redirect to an "edit page" or show modal — implementation depends on your preference
  showMessage("Edit feature not implemented in this template", "info");
  // e.g. window.location.href = `edit-equipment.html?id=${id}`;
};

window.deleteEquipment = async function(id) {
  if (!confirm("Delete this equipment?")) return;
  try {
    const res = await fetch(`${BASE_URL}/equipment/${id}`, { method: "DELETE" });
    if (!res.ok) {
      showMessage("Failed to delete equipment", "danger");
      return;
    }
    showMessage("Equipment deleted", "success");
    setTimeout(() => location.reload(), 600);
  } catch (err) {
    console.error(err);
    showMessage("Server error", "danger");
  }
};

/* ================== Init on DOMContentLoaded ================== */
document.addEventListener("DOMContentLoaded", () => {
  // Auth forms
  handleLoginForm();
  handleRegisterForm();

  // Page-specific inits (safe to call; they will early-return if page not present)
  initEquipmentPage();
  initBookingPage();
  initFeedbackPage();
  initFarmerDashboard();
  initOwnerDashboard();

  // generic: if there is logout link with id logoutBtn anywhere
  const logoutBtn = document.getElementById("logoutBtn");
  if (logoutBtn) {
    logoutBtn.addEventListener("click", (e) => {
      e.preventDefault();
      clearUser();
      showMessage("Logged out", "success");
      setTimeout(() => window.location.href = "login.html", 700);
    });
  }
});
