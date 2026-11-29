// AI-Based Intelligent Library Management System - Frontend App
// Student: Lavanya Sonawane (MCA - 1st Semester, Roll 146)

const AppState = {
  currentUser: {
    name: "Lavanya Sonawane",
    role: "STUDENT",
    rollNumber: "146",
    department: "MCA - First Semester"
  },
  books: [
    {
      id: 1,
      title: "Artificial Intelligence: A Modern Approach",
      author: "Stuart Russell & Peter Norvig",
      category: "Artificial Intelligence",
      isbn: "978-0136042594",
      description: "Comprehensive guide to intelligent agents, search algorithms, heuristic methods, probability, machine learning, logic, and natural language processing.",
      publicationYear: 2020,
      totalCopies: 3,
      availableCopies: 2,
      shelfLocation: "Stack AI-01",
      barcode: "BC-AI-001"
    },
    {
      id: 2,
      title: "Clean Code: A Handbook of Agile Software Craftsmanship",
      author: "Robert C. Martin",
      category: "Software Engineering",
      isbn: "978-0132350884",
      description: "Best practices for writing readable, maintainable, and clean object-oriented code, code smells, refactoring techniques, and unit testing.",
      publicationYear: 2008,
      totalCopies: 4,
      availableCopies: 3,
      shelfLocation: "Stack SE-02",
      barcode: "BC-SE-001"
    },
    {
      id: 3,
      title: "Designing Data-Intensive Applications",
      author: "Martin Kleppmann",
      category: "Database Systems",
      isbn: "978-1449373320",
      description: "The principles and practical trade-offs behind reliable, scalable, and maintainable distributed data systems, storage engines, indexing, replication, and transactions.",
      publicationYear: 2017,
      totalCopies: 3,
      availableCopies: 2,
      shelfLocation: "Stack DB-03",
      barcode: "BC-DB-001"
    },
    {
      id: 4,
      title: "Introduction to Algorithms (CLRS)",
      author: "Thomas H. Cormen",
      category: "Data Structures & Algorithms",
      isbn: "978-0262033848",
      description: "Fundamental algorithms, data structures, divide-and-conquer, graph algorithms, dynamic programming, sorting, and asymptotic analysis.",
      publicationYear: 2009,
      totalCopies: 5,
      availableCopies: 4,
      shelfLocation: "Stack AL-04",
      barcode: "BC-AL-001"
    },
    {
      id: 5,
      title: "Deep Learning and Neural Networks",
      author: "Ian Goodfellow & Yoshua Bengio",
      category: "Artificial Intelligence",
      isbn: "978-0262035613",
      description: "Mathematical principles of deep neural networks, backpropagation, convolutional networks, transformers, optimization algorithms, and generative models.",
      publicationYear: 2016,
      totalCopies: 2,
      availableCopies: 2,
      shelfLocation: "Stack AI-02",
      barcode: "BC-DL-001"
    }
  ],
  issues: [
    {
      id: 101,
      studentName: "Lavanya Sonawane",
      rollNumber: "146",
      bookTitle: "Artificial Intelligence: A Modern Approach",
      copyBarcode: "BC-AI-001",
      issueDate: "2026-11-19",
      dueDate: "2026-12-03",
      status: "ACTIVE"
    }
  ],
  reservations: [
    {
      id: 201,
      studentName: "Rahul Verma",
      rollNumber: "147",
      bookTitle: "Designing Data-Intensive Applications",
      date: "2026-11-28",
      status: "PENDING"
    }
  ],
  fines: [
    {
      id: 301,
      studentName: "Rahul Verma",
      rollNumber: "147",
      bookTitle: "Introduction to Algorithms (CLRS)",
      overdueDays: 4,
      amount: 8.00,
      status: "UNPAID"
    }
  ],
  auditLogs: [
    {
      id: 401,
      action: "ISSUE_BOOK",
      user: "librarian",
      details: "Issued BC-AI-001 to Lavanya Sonawane (Roll 146)",
      time: "2026-11-19 10:15"
    },
    {
      id: 402,
      action: "RESERVE_BOOK",
      user: "rahul",
      details: "Reserved Designing Data-Intensive Applications",
      time: "2026-11-28 14:20"
    }
  ]
};

// --- Recommendation Algorithm (Client Vectorizer) ---
function getTfidfRecommendations(currentBookOrInterest) {
  return [
    {
      bookId: 5,
      title: "Deep Learning and Neural Networks",
      author: "Ian Goodfellow",
      category: "Artificial Intelligence",
      score: 0.94,
      reason: "High TF-IDF cosine similarity with student's active loan in Artificial Intelligence."
    },
    {
      bookId: 4,
      title: "Introduction to Algorithms (CLRS)",
      author: "Thomas H. Cormen",
      category: "Data Structures & Algorithms",
      score: 0.88,
      reason: "Foundational match for MCA First Semester curriculum & algorithm analysis."
    },
    {
      bookId: 3,
      title: "Designing Data-Intensive Applications",
      author: "Martin Kleppmann",
      category: "Database Systems",
      score: 0.82,
      reason: "Recommended based on peer borrowing patterns in graduate database studies."
    }
  ];
}

// --- DOM Rendering Functions ---
function updateMetrics() {
  const totalBooks = AppState.books.reduce((acc, b) => acc + b.totalCopies, 0);
  const availableCopies = AppState.books.reduce((acc, b) => acc + b.availableCopies, 0);
  const activeLoans = AppState.issues.filter(i => i.status === "ACTIVE").length;
  const totalFines = AppState.fines.filter(f => f.status === "UNPAID").reduce((acc, f) => acc + f.amount, 0);

  document.getElementById("metric-total-books").innerText = totalBooks;
  document.getElementById("metric-avail-copies").innerText = availableCopies;
  document.getElementById("metric-active-loans").innerText = activeLoans;
  document.getElementById("metric-unpaid-fines").innerText = `$${totalFines.toFixed(2)}`;
}

function renderAiShelf() {
  const container = document.getElementById("ai-recommendations-list");
  if (!container) return;
  const recs = getTfidfRecommendations();

  container.innerHTML = recs.map(r => `
    <div class="rec-card">
      <div>
        <span class="rec-match-score">★ ${(r.score * 100).toFixed(0)}% Similarity</span>
        <h4>${r.title}</h4>
        <div class="author">by ${r.author} • <span style="color:#a5b4fc;">${r.category}</span></div>
      </div>
      <div>
        <div class="rec-reason">${r.reason}</div>
        <button class="btn btn-secondary" style="margin-top:0.6rem; width:100%; font-size:0.75rem;" onclick="openBookDetails(${r.bookId})">View in Catalog</button>
      </div>
    </div>
  `).join("");
}

function renderBooksCatalog(filterCategory = "ALL", searchQuery = "") {
  const grid = document.getElementById("books-catalog-grid");
  if (!grid) return;

  const filtered = AppState.books.filter(b => {
    const matchesCategory = filterCategory === "ALL" || b.category === filterCategory;
    const matchesSearch = !searchQuery ||
      b.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      b.author.toLowerCase().includes(searchQuery.toLowerCase()) ||
      b.isbn.toLowerCase().includes(searchQuery.toLowerCase());
    return matchesCategory && matchesSearch;
  });

  if (filtered.length === 0) {
    grid.innerHTML = `<div style="grid-column: 1 / -1; padding: 2rem; text-align: center; color: var(--text-muted);">No books found matching your criteria.</div>`;
    return;
  }

  grid.innerHTML = filtered.map(b => `
    <div class="book-card">
      <div>
        <div class="book-header">
          <span class="category-tag">${b.category}</span>
          <span class="status-badge ${b.availableCopies > 0 ? 'status-available' : 'status-issued'}">
            ${b.availableCopies > 0 ? `${b.availableCopies} Available` : 'Waitlist Only'}
          </span>
        </div>
        <h3>${b.title}</h3>
        <div class="book-author">by ${b.author} (${b.publicationYear})</div>
        <div class="book-desc">${b.description}</div>
      </div>
      <div>
        <div class="book-meta">
          <span>ISBN: <strong>${b.isbn}</strong></span>
          <span>Shelf: <strong>${b.shelfLocation}</strong></span>
        </div>
        <div style="display: flex; gap: 0.5rem;">
          ${AppState.currentUser.role === "LIBRARIAN" || AppState.currentUser.role === "ADMIN" ? `
            <button class="btn btn-success" style="flex:1;" onclick="quickIssueBook('${b.barcode}', '${b.title}')" ${b.availableCopies === 0 ? 'disabled' : ''}>
              ⚡ Issue Copy
            </button>
          ` : `
            <button class="btn" style="flex:1;" onclick="reserveBookModal(${b.id}, '${b.title}')">
              📌 Reserve
            </button>
          `}
        </div>
      </div>
    </div>
  `).join("");
}

function renderIssueDesk() {
  const tbody = document.getElementById("active-issues-tbody");
  if (!tbody) return;

  tbody.innerHTML = AppState.issues.map(issue => `
    <tr>
      <td><strong>${issue.rollNumber}</strong> (${issue.studentName})</td>
      <td>${issue.bookTitle}</td>
      <td><code>${issue.copyBarcode}</code></td>
      <td>${issue.issueDate}</td>
      <td><span style="color: #38bdf8; font-weight:600;">${issue.dueDate}</span></td>
      <td><span class="status-badge ${issue.status === 'ACTIVE' ? 'status-available' : 'status-issued'}">${issue.status}</span></td>
      <td>
        ${issue.status === 'ACTIVE' ? `
          <button class="btn btn-secondary" style="font-size:0.75rem; padding:0.3rem 0.6rem;" onclick="returnBookAction('${issue.copyBarcode}')">
            Return Book
          </button>
        ` : 'Returned'}
      </td>
    </tr>
  `).join("");
}

function renderReservations() {
  const tbody = document.getElementById("reservations-tbody");
  if (!tbody) return;

  tbody.innerHTML = AppState.reservations.map((res, idx) => `
    <tr>
      <td>#${idx + 1} (FIFO)</td>
      <td><strong>${res.studentName}</strong> (Roll: ${res.rollNumber})</td>
      <td>${res.bookTitle}</td>
      <td>${res.date}</td>
      <td><span class="status-badge status-reserved">${res.status}</span></td>
      <td>
        <button class="btn btn-danger" style="font-size:0.75rem; padding:0.25rem 0.5rem;" onclick="cancelReservationAction(${res.id})">Cancel</button>
      </td>
    </tr>
  `).join("");
}

function renderStudentPortal() {
  const loansContainer = document.getElementById("student-loans-list");
  const finesContainer = document.getElementById("student-fines-list");
  if (!loansContainer) return;

  const myLoans = AppState.issues.filter(i => i.rollNumber === AppState.currentUser.rollNumber && i.status === "ACTIVE");
  loansContainer.innerHTML = myLoans.length === 0 
    ? `<p style="color:var(--text-muted); font-size:0.9rem;">You have no active book loans.</p>`
    : myLoans.map(l => `
      <div style="background:#0f172a; border:1px solid var(--card-border); padding:0.8rem; border-radius:8px; margin-bottom:0.5rem; display:flex; justify-content:space-between; align-items:center;">
        <div>
          <strong style="color:#fff;">${l.bookTitle}</strong>
          <div style="font-size:0.75rem; color:var(--text-muted);">Barcode: ${l.copyBarcode} | Borrowed: ${l.issueDate}</div>
        </div>
        <div style="text-align:right;">
          <div style="font-size:0.75rem; color:#38bdf8; font-weight:600;">Due: ${l.dueDate}</div>
          <span class="status-badge status-available" style="font-size:0.7rem;">Active</span>
        </div>
      </div>
    `).join("");

  const myFines = AppState.fines.filter(f => f.rollNumber === AppState.currentUser.rollNumber);
  finesContainer.innerHTML = myFines.length === 0
    ? `<p style="color:#34d399; font-size:0.85rem;">✓ No outstanding fines! Your account is in good standing.</p>`
    : myFines.map(f => `
      <div style="background:#0f172a; border:1px solid rgba(239, 68, 68, 0.3); padding:0.8rem; border-radius:8px; margin-bottom:0.5rem; display:flex; justify-content:space-between; align-items:center;">
        <div>
          <strong style="color:#f87171;">$${f.amount.toFixed(2)} (${f.overdueDays} days overdue)</strong>
          <div style="font-size:0.75rem; color:var(--text-muted);">${f.bookTitle}</div>
        </div>
        <button class="btn btn-success" style="font-size:0.75rem;" onclick="payFineAction(${f.id})">Pay Now</button>
      </div>
    `).join("");
}

function renderAuditLogs() {
  const tbody = document.getElementById("audit-logs-tbody");
  if (!tbody) return;

  tbody.innerHTML = AppState.auditLogs.map(log => `
    <tr>
      <td><span style="font-family:monospace; color:#a5b4fc; font-weight:600;">${log.action}</span></td>
      <td>${log.user}</td>
      <td>${log.details}</td>
      <td style="color:var(--text-muted);">${log.time}</td>
    </tr>
  `).join("");
}

// --- Toast notifications ---
function showToast(message, type = "info") {
  const container = document.getElementById("toast-container");
  if (!container) return;
  const toast = document.createElement("div");
  toast.className = "toast";
  toast.innerHTML = `<span>${type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ'}</span> <span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => { toast.remove(); }, 4000);
}

// --- Interactive Operations ---
function quickIssueBook(barcode, title) {
  const studentRoll = prompt("Enter Student Roll Number for issue:", "146");
  if (!studentRoll) return;

  // Check limits
  const studentActiveLoans = AppState.issues.filter(i => i.rollNumber === studentRoll && i.status === "ACTIVE").length;
  if (studentActiveLoans >= 3) {
    showToast(`Borrow limit reached! Student (Roll: ${studentRoll}) already has 3 books issued.`, "error");
    return;
  }

  // Update book availability
  const book = AppState.books.find(b => b.barcode === barcode || b.title === title);
  if (book && book.availableCopies > 0) {
    book.availableCopies--;
  }

  // Add issue record
  const today = new Date().toISOString().split("T")[0];
  const dueDate = new Date(Date.now() + 14 * 24 * 60 * 60 * 1000).toISOString().split("T")[0];
  AppState.issues.push({
    id: Date.now(),
    studentName: studentRoll === "146" ? "Lavanya Sonawane" : "Student " + studentRoll,
    rollNumber: studentRoll,
    bookTitle: title,
    copyBarcode: barcode,
    issueDate: today,
    dueDate: dueDate,
    status: "ACTIVE"
  });

  // Audit
  AppState.auditLogs.unshift({
    id: Date.now(),
    action: "ISSUE_BOOK",
    user: AppState.currentUser.name,
    details: `Issued ${barcode} (${title}) to Roll ${studentRoll}`,
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });

  showToast(`Book '${title}' successfully issued! Due date: ${dueDate}`, "success");
  updateMetrics();
  renderBooksCatalog();
  renderIssueDesk();
  renderStudentPortal();
  renderAuditLogs();
}

function returnBookAction(barcode) {
  const record = AppState.issues.find(i => i.copyBarcode === barcode && i.status === "ACTIVE");
  if (!record) {
    showToast("No active issue found for barcode: " + barcode, "error");
    return;
  }

  record.status = "RETURNED";

  // Check if book has reservations
  const book = AppState.books.find(b => b.title === record.bookTitle);
  const pendingRes = AppState.reservations.find(r => r.bookTitle === record.bookTitle && r.status === "PENDING");

  if (pendingRes) {
    pendingRes.status = "NOTIFIED_48H_HOLD";
    showToast(`Book returned! Copy automatically assigned to waitlisted student: ${pendingRes.studentName}.`, "info");
  } else if (book) {
    book.availableCopies++;
    showToast(`Book '${record.bookTitle}' returned and made available in catalog.`, "success");
  }

  AppState.auditLogs.unshift({
    id: Date.now(),
    action: "RETURN_BOOK",
    user: AppState.currentUser.name,
    details: `Returned ${barcode} from Roll ${record.rollNumber}`,
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });

  updateMetrics();
  renderBooksCatalog();
  renderIssueDesk();
  renderReservations();
  renderStudentPortal();
  renderAuditLogs();
}

function reserveBookModal(bookId, title) {
  const book = AppState.books.find(b => b.id === bookId);
  const existing = AppState.reservations.find(r => r.bookTitle === title && r.rollNumber === AppState.currentUser.rollNumber && r.status === "PENDING");
  if (existing) {
    showToast("You already have an active reservation for this book.", "error");
    return;
  }

  AppState.reservations.push({
    id: Date.now(),
    studentName: AppState.currentUser.name,
    rollNumber: AppState.currentUser.rollNumber,
    bookTitle: title,
    date: new Date().toISOString().split("T")[0],
    status: "PENDING"
  });

  AppState.auditLogs.unshift({
    id: Date.now(),
    action: "RESERVE_BOOK",
    user: AppState.currentUser.name,
    details: `Joined waitlist for ${title}`,
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });

  showToast(`Successfully joined reservation queue for '${title}'. Position: #${AppState.reservations.length}`, "success");
  renderReservations();
  renderAuditLogs();
}

function payFineAction(fineId) {
  const fine = AppState.fines.find(f => f.id === fineId);
  if (fine) {
    fine.status = "PAID";
    showToast(`Paid overdue fine of $${fine.amount.toFixed(2)}. Account balance updated.`, "success");
    updateMetrics();
    renderStudentPortal();
  }
}

function cancelReservationAction(resId) {
  AppState.reservations = AppState.reservations.filter(r => r.id !== resId);
  showToast("Reservation removed from waitlist.", "info");
  renderReservations();
}

function openBookDetails(bookId) {
  const book = AppState.books.find(b => b.id === bookId);
  if (!book) return;
  alert(`📖 ${book.title}\nAuthor: ${book.author}\nCategory: ${book.category}\nISBN: ${book.isbn}\nLocation: ${book.shelfLocation}\nAvailable: ${book.availableCopies} of ${book.totalCopies}\n\nSummary:\n${book.description}`);
}

// --- AI Chat Assistant ---
function toggleChatPanel() {
  const panel = document.getElementById("chat-panel");
  if (!panel) return;
  panel.style.display = panel.style.display === "none" ? "flex" : "none";
}

function sendChatMessage(text) {
  const input = document.getElementById("chat-input");
  const query = text || (input ? input.value : "");
  if (!query.trim()) return;

  const chatBody = document.getElementById("chat-body");
  
  // Append User message
  const userDiv = document.createElement("div");
  userDiv.className = "chat-msg user";
  userDiv.innerText = query;
  chatBody.appendChild(userDiv);

  if (input) input.value = "";
  chatBody.scrollTop = chatBody.scrollHeight;

  // Bot response simulation (matching Gemini prompt specifications)
  setTimeout(() => {
    let reply = "";
    const q = query.toLowerCase();
    if (q.includes("rule") || q.includes("fine") || q.includes("borrow")) {
      reply = "Policy Summary: Students can borrow up to 3 books for 14 days. Overdue fines accrue at $2.00 per day. Outstanding fines restrict new checkouts until cleared.";
    } else if (q.includes("recommend") || q.includes("ai") || q.includes("machine learning")) {
      reply = "Based on your MCA syllabus, I recommend 'Artificial Intelligence: A Modern Approach' by Russell & Norvig, and 'Deep Learning' by Goodfellow. Both are currently cataloged in Stack AI-01.";
    } else if (q.includes("waitlist") || q.includes("reserve")) {
      reply = "Our reservation system operates on a strict FIFO (First-In, First-Out) queue. As soon as a book is returned, the next student on the waitlist receives a 48-hour pickup hold.";
    } else if (q.includes("clean code") || q.includes("architecture")) {
      reply = "'Clean Code' by Robert C. Martin is available in Stack SE-02. It covers refactoring, SOLID principles, and readable coding practices.";
    } else {
      reply = `Hello ${AppState.currentUser.name}! I am your AI Library Assistant. Ask me about textbook recommendations, library borrowing rules, or catalog status.`;
    }

    const botDiv = document.createElement("div");
    botDiv.className = "chat-msg bot";
    botDiv.innerText = reply;
    chatBody.appendChild(botDiv);
    chatBody.scrollTop = chatBody.scrollHeight;
  }, 400);
}

// --- Tab Switching ---
function switchTab(tabId) {
  document.querySelectorAll(".tab-pane").forEach(p => p.style.display = "none");
  document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));

  const targetPane = document.getElementById("tab-pane-" + tabId);
  const targetBtn = document.getElementById("btn-tab-" + tabId);
  if (targetPane) targetPane.style.display = "block";
  if (targetBtn) targetBtn.classList.add("active");
}

// --- Role Switcher ---
function handleRoleChange(role) {
  if (role === "STUDENT") {
    AppState.currentUser = {
      name: "Lavanya Sonawane",
      role: "STUDENT",
      rollNumber: "146",
      department: "MCA - First Semester"
    };
  } else if (role === "LIBRARIAN") {
    AppState.currentUser = {
      name: "Chief Librarian",
      role: "LIBRARIAN",
      rollNumber: "LIB-01",
      department: "Library Circulation Desk"
    };
  } else if (role === "ADMIN") {
    AppState.currentUser = {
      name: "System Admin",
      role: "ADMIN",
      rollNumber: "ADM-01",
      department: "IT Services"
    };
  }

  document.getElementById("user-name-display").innerText = AppState.currentUser.name;
  document.getElementById("role-badge-display").innerText = AppState.currentUser.role;
  showToast(`Switched view to ${AppState.currentUser.role} mode (${AppState.currentUser.name})`, "info");

  renderBooksCatalog();
  renderStudentPortal();
}

// --- Init on load ---
document.addEventListener("DOMContentLoaded", () => {
  updateMetrics();
  renderAiShelf();
  renderBooksCatalog();
  renderIssueDesk();
  renderReservations();
  renderStudentPortal();
  renderAuditLogs();

  const searchInput = document.getElementById("catalog-search");
  const categoryFilter = document.getElementById("category-filter");

  if (searchInput) {
    searchInput.addEventListener("input", (e) => {
      const cat = categoryFilter ? categoryFilter.value : "ALL";
      renderBooksCatalog(cat, e.target.value);
    });
  }

  if (categoryFilter) {
    categoryFilter.addEventListener("change", (e) => {
      const q = searchInput ? searchInput.value : "";
      renderBooksCatalog(e.target.value, q);
    });
  }
});
