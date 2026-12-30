(() => {
  const COMMUNES = {
    SAINT_HERBLAIN: { id: 'SAINT_HERBLAIN', label: 'Saint-Herblain', dot: '#6E3485', bg: '#ECE0F2', text: '#3D194E' },
    NANTES: { id: 'NANTES', label: 'Nantes', dot: '#1F7A4D', bg: '#DCEEE3', text: '#144B2F' },
    COUERON: { id: 'COUERON', label: 'Couëron', dot: '#2B6CB0', bg: '#DCE8F6', text: '#17406D' },
    INDRE: { id: 'INDRE', label: 'Indre', dot: '#D96B27', bg: '#FCE6D7', text: '#73320B' },
  };

  const SERVICES = {
    MECHES: { id: 'MECHES', label: 'Mèches', desc: 'Éclaircissement structuré et lumineux', defaultDur: 90, img: 'assets/meches.jpg' },
    OMBRE_HAIR: { id: 'OMBRE_HAIR', label: 'Ombré Hair', desc: 'Fondu naturel racines vers pointes', defaultDur: 120, img: 'assets/ombre.jpg' },
    BALAYAGE: { id: 'BALAYAGE', label: 'Balayage', desc: 'Reflets soleil tout en douceur', defaultDur: 105, img: 'assets/balayage.jpg' },
  };

  const SLOTS = [9 * 60, 10 * 60 + 30, 14 * 60, 16 * 60];

  const WEEK_DAYS = [
    { id: 'lun_29', fullLabel: 'Lun. 29 déc.', chip: 'Lun. 29', sub: 'Déc.' },
    { id: 'mar_30', fullLabel: 'Mar. 30 déc.', chip: 'Mar. 30', sub: 'Déc.' },
    { id: 'mer_31', fullLabel: 'Mer. 31 déc.', chip: 'Mer. 31', sub: 'Déc.' },
    { id: 'jeu_01', fullLabel: 'Jeu. 1 jan.', chip: 'Jeu. 1', sub: 'Jan.' },
    { id: 'ven_02', fullLabel: 'Ven. 2 jan.', chip: 'Ven. 2', sub: 'Jan.' },
    { id: 'sam_03', fullLabel: 'Sam. 3 jan.', chip: 'Sam. 3', sub: 'Jan.' },
  ];

  const state = {
    role: 'CLIENT', // CLIENT | STYLIST
    clientTab: 'BOOKING', // BOOKING | SERVICES
    stylistTab: 'AGENDA', // AGENDA | CLIENTS
    activeClientId: null,
    activeFileTab: 'HISTORIQUE', // HISTORIQUE | DETAILS | NOTES
    showDurationEditor: false,
    durations: { MECHES: 90, OMBRE_HAIR: 120, BALAYAGE: 105 },
    selectedService: 'MECHES',
    selectedCommune: 'SAINT_HERBLAIN',
    selectedDayId: 'lun_29',
    selectedSlot: 10 * 60 + 30,
    bookingName: '',
    bookingNote: '',
    confirmation: null,
    agendaFilter: null,
    weekOffset: 0,
    lastBookedId: null,
    clients: [
      {
        id: 'emma',
        fullName: 'Emma Laurent',
        shortName: 'Emma L.',
        phone: '06 12 34 56 78',
        commune: 'SAINT_HERBLAIN',
        neighborhood: 'Quartier Tillay',
        loyalty: 'Cliente fidèle',
        formula: 'Blond doré 8.3 + oxydant 20 vol.',
        processing: '1h30 (pose 35 min)',
        notes: 'Cliente satisfaite. Préférer les mèches fines autour du visage. Cheveux légèrement sensibilisés sur les pointes.',
        touchUp: 'Mar. 17 mars 2026',
        photoCaption: 'Suivi du 15 sept. 2025',
        history: [
          { date: 'Mar. 30 déc. 2025', service: 'OMBRE_HAIR', dur: 105, color: 'châtain miel', commune: 'SAINT_HERBLAIN', upcoming: true },
          { date: 'Lun. 15 sept. 2025', service: 'MECHES', dur: 90, color: 'blond doré', commune: 'SAINT_HERBLAIN' },
          { date: 'Ven. 20 juin 2025', service: 'BALAYAGE', dur: 105, color: 'caramel', commune: 'SAINT_HERBLAIN' },
        ],
      },
      {
        id: 'claire',
        fullName: 'Claire Dupont',
        shortName: 'Claire D.',
        phone: '06 23 45 67 89',
        commune: 'SAINT_HERBLAIN',
        neighborhood: 'Quartier Bourg',
        loyalty: 'Cliente fidèle',
        formula: 'Poudre argile + 20 vol. · Patine 9.12',
        processing: '1h30 (pose 30 min)',
        notes: 'Apprécie un résultat fondu et très lumineux. Bon éclairage près de la baie vitrée.',
        touchUp: 'Lun. 23 mars 2026',
        photoCaption: 'Suivi du 6 oct. 2025',
        history: [
          { date: 'Lun. 29 déc. 2025', service: 'MECHES', dur: 90, color: 'blond beige', commune: 'SAINT_HERBLAIN', upcoming: true },
          { date: 'Lun. 6 oct. 2025', service: 'BALAYAGE', dur: 105, color: 'miel doux', commune: 'SAINT_HERBLAIN' },
        ],
      },
      {
        id: 'lea',
        fullName: 'Léa Bernard',
        shortName: 'Léa B.',
        phone: '06 34 56 78 90',
        commune: 'NANTES',
        neighborhood: 'Quartier Procé',
        loyalty: 'Cliente régulière',
        formula: 'Balayage air libre 30 vol. · Gloss 8.21',
        processing: '1h45 (pose 40 min)',
        notes: 'Cheveux épais et ondulés. Prévoir 15 min de marge pour le coiffage final.',
        touchUp: 'Mer. 25 mars 2026',
        photoCaption: 'Suivi du 12 sept. 2025',
        history: [
          { date: 'Mer. 31 déc. 2025', service: 'BALAYAGE', dur: 105, color: 'noisette doré', commune: 'NANTES', upcoming: true },
          { date: 'Ven. 12 sept. 2025', service: 'OMBRE_HAIR', dur: 120, color: 'caramel chaud', commune: 'NANTES' },
        ],
      },
      {
        id: 'manon',
        fullName: 'Manon Petit',
        shortName: 'Manon P.',
        phone: '06 45 67 89 01',
        commune: 'NANTES',
        neighborhood: 'Île de Nantes',
        loyalty: 'Nouvelle cliente',
        formula: 'Voiles fins 20 vol. · Patine 9.03',
        processing: '1h30 (pose 25 min)',
        notes: 'Cuir chevelu sensible. Travailler à 1 cm des racines. Rendu très discret.',
        touchUp: 'Ven. 20 mars 2026',
        photoCaption: 'Première fiche',
        history: [
          { date: 'Mer. 31 déc. 2025', service: 'MECHES', dur: 90, color: 'sable naturel', commune: 'NANTES', upcoming: true },
        ],
      },
      {
        id: 'julie',
        fullName: 'Julie Richard',
        shortName: 'Julie R.',
        phone: '06 56 78 90 12',
        commune: 'COUERON',
        neighborhood: 'Centre-bourg',
        loyalty: 'Cliente fidèle',
        formula: 'Ombré progressif 20/30 vol. · Patine 7.34',
        processing: '2h (pose 40 min)',
        notes: 'Base naturelle châtain foncé. Souhaite conserver de la profondeur en racine.',
        touchUp: 'Jeu. 2 avril 2026',
        photoCaption: 'Suivi du 4 sept. 2025',
        history: [
          { date: 'Jeu. 1 jan. 2026', service: 'OMBRE_HAIR', dur: 120, color: 'cuivré miel', commune: 'COUERON', upcoming: true },
          { date: 'Jeu. 4 sept. 2025', service: 'BALAYAGE', dur: 105, color: 'ambre doux', commune: 'COUERON' },
        ],
      },
      {
        id: 'sarah',
        fullName: 'Sarah Kovac',
        shortName: 'Sarah K.',
        phone: '06 67 89 01 23',
        commune: 'INDRE',
        neighborhood: 'Basse-Indre',
        loyalty: 'Cliente fidèle',
        formula: 'Balayage crêpé 20 vol. · Patine 9.13',
        processing: '1h45 (pose 35 min)',
        notes: 'Stationnement facile devant la maison. Préfère un rendez-vous le matin.',
        touchUp: 'Ven. 27 mars 2026',
        photoCaption: 'Suivi du 18 août 2025',
        history: [
          { date: 'Ven. 2 jan. 2026', service: 'BALAYAGE', dur: 105, color: 'blond vanille', commune: 'INDRE', upcoming: true },
          { date: 'Lun. 18 août 2025', service: 'MECHES', dur: 90, color: 'doré clair', commune: 'INDRE' },
        ],
      },
    ],
    appointments: [
      { id: 'apt_1', dayId: 'lun_29', start: 9 * 60, dur: 90, clientId: 'claire', name: 'Claire D.', commune: 'SAINT_HERBLAIN', service: 'MECHES' },
      { id: 'apt_2', dayId: 'lun_29', start: 14 * 60, dur: 105, clientId: 'emma', name: 'Emma L.', commune: 'SAINT_HERBLAIN', service: 'BALAYAGE' },
      { id: 'apt_3', dayId: 'mar_30', start: 9 * 60, dur: 120, clientId: 'emma', name: 'Emma L.', commune: 'SAINT_HERBLAIN', service: 'OMBRE_HAIR' },
      { id: 'apt_4', dayId: 'mer_31', start: 10 * 60, dur: 105, clientId: 'lea', name: 'Léa B.', commune: 'NANTES', service: 'BALAYAGE' },
      { id: 'apt_5', dayId: 'mer_31', start: 15 * 60, dur: 90, clientId: 'manon', name: 'Manon P.', commune: 'NANTES', service: 'MECHES' },
      { id: 'apt_6', dayId: 'jeu_01', start: 14 * 60, dur: 120, clientId: 'julie', name: 'Julie R.', commune: 'COUERON', service: 'OMBRE_HAIR' },
      { id: 'apt_7', dayId: 'ven_02', start: 9 * 60 + 30, dur: 105, clientId: 'sarah', name: 'Sarah K.', commune: 'INDRE', service: 'BALAYAGE' },
      { id: 'apt_8', dayId: 'sam_03', start: 11 * 60, dur: 90, clientId: 'lea', name: 'Léa B.', commune: 'NANTES', service: 'MECHES' },
    ],
  };

  const formatMinutes = (m) => `${String(Math.floor(m / 60)).padStart(2, '0')}h${String(m % 60).padStart(2, '0')}`;
  const formatDuration = (m) => {
    const h = Math.floor(m / 60);
    const r = m % 60;
    if (h === 0) return `${r} min`;
    if (r === 0) return `${h}h`;
    return `${h}h${String(r).padStart(2, '0')}`;
  };
  const escapeHtml = (s) => String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const isSameSector = (dayId, commune) => state.appointments.some((a) => a.dayId === dayId && a.commune === commune);
  const getOrderedDays = (commune) => [
    ...WEEK_DAYS.filter((d) => isSameSector(d.id, commune)),
    ...WEEK_DAYS.filter((d) => !isSameSector(d.id, commune)),
  ];
  const getAvailableSlots = (dayId, serviceId) => {
    const dur = state.durations[serviceId];
    const dayApts = state.appointments.filter((a) => a.dayId === dayId);
    return SLOTS.filter((start) => {
      const end = start + dur;
      return dayApts.every((a) => !(start < a.start + a.dur && end > a.start));
    });
  };
  const syncRecommended = () => {
    const ordered = getOrderedDays(state.selectedCommune);
    const bestDay = ordered.find((d) => getAvailableSlots(d.id, state.selectedService).length > 0) || ordered[0];
    state.selectedDayId = bestDay.id;
    const avail = getAvailableSlots(bestDay.id, state.selectedService);
    state.selectedSlot = avail.length ? avail[0] : SLOTS[0];
  };
  syncRecommended();

  const weekLabel = () => {
    if (state.weekOffset === -1) return 'Lun. 22 déc. → Dim. 28 déc.';
    if (state.weekOffset === 1) return 'Lun. 5 jan. → Dim. 11 jan.';
    return 'Lun. 29 déc. → Dim. 4 jan.';
  };

  // DOM helpers
  const contentEl = document.getElementById('app-content');
  const bottomNavEl = document.getElementById('bottom-nav');
  const roleLabelEl = document.getElementById('role-label');
  const roleBtnEl = document.getElementById('role-toggle-btn');
  const roleDropdownEl = document.getElementById('role-dropdown');
  const headerTitleEl = document.getElementById('header-title');
  const headerSubtitleEl = document.getElementById('header-subtitle');
  const headerIconEl = document.getElementById('header-icon');

  // Role menu wiring
  roleBtnEl.addEventListener('click', (e) => {
    e.stopPropagation();
    const open = !roleDropdownEl.classList.contains('hidden');
    roleDropdownEl.classList.toggle('hidden', open);
    roleBtnEl.setAttribute('aria-expanded', String(!open));
  });
  document.addEventListener('click', () => {
    roleDropdownEl.classList.add('hidden');
    roleBtnEl.setAttribute('aria-expanded', 'false');
  });
  roleDropdownEl.querySelectorAll('.role-option').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.role = btn.dataset.role;
      if (state.role === 'CLIENT') state.activeClientId = null;
      roleDropdownEl.classList.add('hidden');
      render();
    });
  });

  // Edit client modal wiring
  const editModal = document.getElementById('edit-modal');
  const openEditModal = () => {
    const client = state.clients.find((c) => c.id === state.activeClientId);
    if (!client) return;
    document.getElementById('edit-formula').value = client.formula;
    document.getElementById('edit-processing').value = client.processing;
    document.getElementById('edit-touchup').value = client.touchUp;
    document.getElementById('edit-notes').value = client.notes;
    editModal.classList.remove('hidden');
  };
  document.getElementById('edit-cancel-btn').addEventListener('click', () => editModal.classList.add('hidden'));
  editModal.addEventListener('click', (e) => {
    if (e.target === editModal) editModal.classList.add('hidden');
  });
  document.getElementById('edit-client-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const client = state.clients.find((c) => c.id === state.activeClientId);
    if (!client) return;
    client.formula = document.getElementById('edit-formula').value.trim() || client.formula;
    client.processing = document.getElementById('edit-processing').value.trim() || client.processing;
    client.touchUp = document.getElementById('edit-touchup').value.trim() || client.touchUp;
    client.notes = document.getElementById('edit-notes').value.trim();
    editModal.classList.add('hidden');
    render();
  });

  function renderHeaderAndNav() {
    roleLabelEl.textContent = state.role === 'CLIENT' ? 'Cliente' : 'Coiffeuse';
    roleDropdownEl.querySelectorAll('.role-option').forEach((opt) => {
      const isAct = opt.dataset.role === state.role;
      opt.classList.toggle('active', isAct);
      opt.querySelector('.role-check').textContent = isAct ? '✓' : '';
    });

    const isFile = state.role === 'STYLIST' && state.activeClientId;
    if (isFile) {
      headerTitleEl.textContent = 'Fiche Cliente';
      headerSubtitleEl.textContent = '';
      headerIconEl.innerHTML = '👤';
    } else if (state.role === 'CLIENT') {
      headerTitleEl.textContent = 'Ma Coiffeuse à Domicile';
      headerSubtitleEl.textContent = 'Beauté & Bien-être près de chez vous';
      headerIconEl.innerHTML = '🏠';
    } else {
      headerTitleEl.textContent = 'Ma Coiffeuse à Domicile';
      headerSubtitleEl.textContent = state.stylistTab === 'AGENDA' ? 'Agenda de la semaine' : `Mes clientes (${state.clients.length})`;
      headerIconEl.innerHTML = '📅';
    }

    if (state.role === 'CLIENT') {
      bottomNavEl.innerHTML = `
        <button class="nav-item ${state.clientTab === 'BOOKING' ? 'active' : ''}" data-ctab="BOOKING">
          <span>📅</span><span>Réserver</span>
        </button>
        <button class="nav-item ${state.clientTab === 'SERVICES' ? 'active' : ''}" data-ctab="SERVICES">
          <span>⏱</span><span>Durées</span>
        </button>
      `;
      bottomNavEl.querySelectorAll('[data-ctab]').forEach((b) => {
        b.onclick = () => {
          state.clientTab = b.dataset.ctab;
          render();
        };
      });
    } else {
      const agendaActive = state.stylistTab === 'AGENDA' && !state.activeClientId;
      const clientsActive = state.stylistTab === 'CLIENTS' || !!state.activeClientId;
      bottomNavEl.innerHTML = `
        <button class="nav-item ${agendaActive ? 'active' : ''}" data-stab="AGENDA">
          <span>📅</span><span>Agenda</span>
        </button>
        <button class="nav-item ${clientsActive ? 'active' : ''}" data-stab="CLIENTS">
          <span>👥</span><span>Clientes</span>
        </button>
      `;
      bottomNavEl.querySelectorAll('[data-stab]').forEach((b) => {
        b.onclick = () => {
          state.stylistTab = b.dataset.stab;
          state.activeClientId = null;
          render();
        };
      });
    }
  }

  function renderBooking() {
    if (state.confirmation) {
      const c = state.confirmation;
      const com = COMMUNES[c.apt.commune];
      contentEl.innerHTML = `
        <div class="confirm-hero">
          <div class="confirm-circle">✓</div>
          <h2>Rendez-vous confirmé</h2>
          <p class="muted-note">Votre demande de démonstration a été ajoutée immédiatement à l'agenda de la coiffeuse.</p>
        </div>
        <div class="card">
          ${c.sameSector ? `<div class="honey-banner"><span>📅</span><div><strong>Déjà dans votre secteur ce jour-là</strong><span>à ${com.label} — trajet optimisé</span></div></div>` : ''}
          <div class="summary-row"><span class="muted-note">Cliente</span><strong>${escapeHtml(c.apt.name)}</strong></div>
          <div class="summary-row"><span class="muted-note">Prestation</span><strong>${SERVICES[c.apt.service].label} (≈ ${formatDuration(c.apt.dur)})</strong></div>
          <div class="summary-row"><span class="muted-note">Commune</span><span class="commune-pill" style="background:${com.bg};color:${com.text}"><span class="dot" style="background:${com.dot}"></span>${com.label}</span></div>
          <div class="summary-row"><span class="muted-note">Créneau</span><strong>${c.dayLabel} · ${formatMinutes(c.apt.start)} – ${formatMinutes(c.apt.start + c.apt.dur)}</strong></div>
          ${c.apt.note ? `<div class="summary-row"><span class="muted-note">Précision</span><strong>${escapeHtml(c.apt.note)}</strong></div>` : ''}
        </div>
        <p class="muted-note" style="text-align:center;">Mode démo : aucun SMS envoyé, aucun paiement demandé, données en mémoire uniquement.</p>
        <button id="go-agenda-btn" class="btn-primary">Voir dans l'agenda coiffeuse →</button>
        <button id="new-book-btn" class="btn-outlined">Nouvelle réservation</button>
      `;
      document.getElementById('go-agenda-btn').onclick = () => {
        state.role = 'STYLIST';
        state.stylistTab = 'AGENDA';
        state.activeClientId = null;
        state.agendaFilter = null;
        render();
      };
      document.getElementById('new-book-btn').onclick = () => {
        state.confirmation = null;
        state.bookingNote = '';
        syncRecommended();
        render();
      };
      return;
    }

    const orderedDays = getOrderedDays(state.selectedCommune);
    const availSlots = getAvailableSlots(state.selectedDayId, state.selectedService);
    const selDur = state.durations[state.selectedService];
    const sameSec = isSameSector(state.selectedDayId, state.selectedCommune);
    const canConfirm = availSlots.includes(state.selectedSlot);

    contentEl.innerHTML = `
      <section>
        <div class="step-heading"><span class="step-badge">1</span><h2>Choisissez votre prestation</h2></div>
        <div class="services-grid">
          ${Object.values(SERVICES).map((s) => `
            <button type="button" class="service-card ${state.selectedService === s.id ? 'selected' : ''}" data-service="${s.id}">
              <div class="service-img-wrap">
                <img src="${s.img}" alt="${s.label}" />
                ${state.selectedService === s.id ? '<span class="check-dot">✓</span>' : ''}
              </div>
              <span class="service-title">${s.label}</span>
              <span class="service-duration">(≈ ${formatDuration(state.durations[s.id])})</span>
            </button>
          `).join('')}
        </div>
        <div class="inline-link-row">
          <span class="muted-note">Durées indicatives, sans tarif affiché</span>
          <button type="button" id="toggle-dur-btn" class="text-btn">${state.showDurationEditor ? 'Masquer' : 'Modifier'}</button>
        </div>
        ${state.showDurationEditor ? `
          <div class="stepper-list">
            ${Object.values(SERVICES).map((s) => `
              <div class="stepper-card">
                <div><strong>${s.label}</strong><div class="muted-note">Durée modifiable</div></div>
                <div class="stepper-controls">
                  <button type="button" class="stepper-btn" data-dsvc="${s.id}" data-delta="-15" aria-label="Réduire de 15 min">−</button>
                  <span class="stepper-val">${formatDuration(state.durations[s.id])}</span>
                  <button type="button" class="stepper-btn" data-dsvc="${s.id}" data-delta="15" aria-label="Augmenter de 15 min">+</button>
                </div>
              </div>
            `).join('')}
          </div>
        ` : ''}
      </section>

      <section>
        <div class="step-heading"><span class="step-badge">2</span><h2>Choisissez votre commune</h2></div>
        <div class="communes-grid">
          ${Object.values(COMMUNES).map((c) => {
            const sel = state.selectedCommune === c.id;
            return `
              <button type="button" class="commune-btn ${sel ? 'selected' : ''}" data-commune="${c.id}">
                ${!sel ? `<span class="dot" style="background:${c.dot}"></span>` : ''}
                <span>${c.label}</span>
                ${sel ? '<span class="dot-check">✓</span>' : ''}
              </button>
            `;
          }).join('')}
        </div>
      </section>

      <section>
        <div class="step-heading"><span class="step-badge">3</span><h2>Sélectionnez un créneau</h2></div>
        ${sameSec ? `
          <div class="honey-banner" style="margin-bottom:10px;">
            <span style="font-size:20px;">📅</span>
            <div>
              <strong>Déjà dans votre secteur ce jour-là</strong>
              <span>à ${COMMUNES[state.selectedCommune].label} — trajet optimisé</span>
            </div>
          </div>
        ` : ''}
        <p class="muted-note" style="margin-bottom:4px;">Jours proposés en priorité pour ${COMMUNES[state.selectedCommune].label} :</p>
        <div class="days-scroll">
          ${orderedDays.map((d) => {
            const sel = d.id === state.selectedDayId;
            const sec = isSameSector(d.id, state.selectedCommune);
            return `
              <button type="button" class="day-card ${sec ? 'same-sector' : ''} ${sel ? 'selected' : ''}" data-day="${d.id}">
                <span class="day-main">${d.chip}</span>
                <span class="day-sub">${sec ? 'Secteur ★' : d.sub}</span>
              </button>
            `;
          }).join('')}
        </div>
        <div class="slots-row" style="margin-top:8px;">
          ${SLOTS.map((slot) => {
            const avail = availSlots.includes(slot);
            const sel = avail && state.selectedSlot === slot;
            return `
              <button type="button" class="slot-btn ${sel ? 'selected' : ''}" data-slot="${slot}" ${avail ? '' : 'disabled'}>
                ${avail ? formatMinutes(slot) : 'Occupé'}
              </button>
            `;
          }).join('')}
        </div>
        <p class="muted-note" style="margin-top:8px;">
          ${availSlots.length
            ? `Fin estimée : ${formatMinutes(state.selectedSlot + selDur)} (${formatDuration(selDur)})`
            : `Aucun créneau libre ce jour pour ${formatDuration(selDur)}. Choisissez un autre jour.`}
        </p>
      </section>

      <section class="card">
        <strong style="font-size:14px;">Vos coordonnées (démo, optionnel)</strong>
        <label class="field-label">
          Prénom et nom
          <input id="booking-name-input" type="text" placeholder="Ex. Camille Moreau" value="${escapeHtml(state.bookingName)}" />
        </label>
        <label class="field-label">
          Précision pour la coiffeuse (facultatif)
          <input id="booking-note-input" type="text" placeholder="Ex. cheveux fins, reflets naturels" value="${escapeHtml(state.bookingNote)}" />
        </label>
        <div class="quick-chips">
          <span>Exemples rapides :</span>
          <button type="button" class="quick-chip" data-qname="Emma Laurent">Emma Laurent</button>
          <button type="button" class="quick-chip" data-qname="Camille Moreau">Camille Moreau</button>
        </div>
      </section>

      <div>
        <button type="button" id="confirm-btn" class="btn-primary" ${canConfirm ? '' : 'disabled'}>
          📅 Confirmer ma réservation →
        </button>
        <p class="muted-note" style="text-align:center;margin-top:6px;">Démonstration : aucun paiement ni message réel envoyé.</p>
      </div>
    `;

    contentEl.querySelectorAll('[data-service]').forEach((b) => {
      b.onclick = () => {
        state.selectedService = b.dataset.service;
        const avail = getAvailableSlots(state.selectedDayId, state.selectedService);
        if (avail.length && !avail.includes(state.selectedSlot)) state.selectedSlot = avail[0];
        render();
      };
    });
    document.getElementById('toggle-dur-btn').onclick = () => {
      state.showDurationEditor = !state.showDurationEditor;
      render();
    };
    contentEl.querySelectorAll('[data-dsvc]').forEach((b) => {
      b.onclick = () => {
        const s = b.dataset.dsvc;
        const d = Number(b.dataset.delta);
        state.durations[s] = Math.min(240, Math.max(45, state.durations[s] + d));
        const avail = getAvailableSlots(state.selectedDayId, state.selectedService);
        if (avail.length && !avail.includes(state.selectedSlot)) state.selectedSlot = avail[0];
        render();
      };
    });
    contentEl.querySelectorAll('[data-commune]').forEach((b) => {
      b.onclick = () => {
        state.selectedCommune = b.dataset.commune;
        syncRecommended();
        render();
      };
    });
    contentEl.querySelectorAll('[data-day]').forEach((b) => {
      b.onclick = () => {
        state.selectedDayId = b.dataset.day;
        const avail = getAvailableSlots(state.selectedDayId, state.selectedService);
        if (avail.length && !avail.includes(state.selectedSlot)) state.selectedSlot = avail[0];
        render();
      };
    });
    contentEl.querySelectorAll('[data-slot]').forEach((b) => {
      b.onclick = () => {
        state.selectedSlot = Number(b.dataset.slot);
        render();
      };
    });
    document.getElementById('booking-name-input').oninput = (e) => { state.bookingName = e.target.value; };
    document.getElementById('booking-note-input').oninput = (e) => { state.bookingNote = e.target.value; };
    contentEl.querySelectorAll('[data-qname]').forEach((b) => {
      b.onclick = () => {
        state.bookingName = b.dataset.qname;
        render();
      };
    });
    document.getElementById('confirm-btn').onclick = () => {
      if (!canConfirm) return;
      const dayItem = WEEK_DAYS.find((d) => d.id === state.selectedDayId);
      const dur = state.durations[state.selectedService];
      const wasSameSector = isSameSector(dayItem.id, state.selectedCommune);
      const fullName = state.bookingName.trim() || 'Camille Moreau';
      let existing = state.clients.find((c) => c.fullName.toLowerCase() === fullName.toLowerCase() || c.shortName.toLowerCase() === fullName.toLowerCase());
      const newHist = {
        date: `${dayItem.fullLabel} (à venir)`,
        service: state.selectedService,
        dur,
        color: state.bookingNote.trim() || 'à définir au diagnostic',
        commune: state.selectedCommune,
        upcoming: true,
      };
      if (existing) {
        existing.history.unshift(newHist);
      } else {
        const parts = fullName.split(/\s+/).filter(Boolean);
        const shortName = parts.length >= 2 ? `${parts[0]} ${parts[1][0].toUpperCase()}.` : fullName;
        existing = {
          id: `cli_${Date.now()}`,
          fullName,
          shortName,
          phone: '06 00 00 00 00',
          commune: state.selectedCommune,
          neighborhood: `Secteur ${COMMUNES[state.selectedCommune].label}`,
          loyalty: 'Nouvelle cliente',
          formula: 'À définir lors du diagnostic',
          processing: 'À ajuster selon le cheveu',
          notes: state.bookingNote.trim() || 'Fiche créée depuis la réservation démo.',
          touchUp: 'À définir après le 1er RDV',
          photoCaption: 'Emplacement photo initial',
          history: [newHist],
        };
        state.clients.unshift(existing);
      }
      const newApt = {
        id: `apt_${Date.now()}`,
        dayId: dayItem.id,
        start: state.selectedSlot,
        dur,
        clientId: existing.id,
        name: existing.shortName,
        commune: state.selectedCommune,
        service: state.selectedService,
        isNew: true,
        note: state.bookingNote.trim(),
      };
      state.appointments.push(newApt);
      state.lastBookedId = newApt.id;
      state.confirmation = { apt: newApt, sameSector: wasSameSector, dayLabel: dayItem.fullLabel };
      render();
    };
  }

  function renderServicesInfo() {
    contentEl.innerHTML = `
      <div>
        <h2 style="font-family:'Fraunces',serif;font-size:22px;">Prestations &amp; durées d'exemple</h2>
        <p class="muted-note" style="margin-top:4px;">Ajustez librement les durées pour tester le calcul des créneaux. Aucun tarif n'est affiché.</p>
      </div>
      ${Object.values(SERVICES).map((s) => `
        <div class="card">
          <div style="display:flex;align-items:center;gap:12px;">
            <img src="${s.img}" alt="${s.label}" style="width:64px;height:64px;border-radius:12px;object-fit:cover;" />
            <div>
              <strong style="font-size:16px;">${s.label}</strong>
              <p class="muted-note">${s.desc}</p>
            </div>
          </div>
          <div class="stepper-card" style="padding:8px 10px;">
            <span>Durée ${s.label.toLowerCase()}</span>
            <div class="stepper-controls">
              <button type="button" class="stepper-btn" data-dsvc="${s.id}" data-delta="-15">−</button>
              <span class="stepper-val">${formatDuration(state.durations[s.id])}</span>
              <button type="button" class="stepper-btn" data-dsvc="${s.id}" data-delta="15">+</button>
            </div>
          </div>
        </div>
      `).join('')}
      <div class="card">
        <strong>Communes desservies</strong>
        <div style="display:flex;flex-wrap:wrap;gap:8px;">
          ${Object.values(COMMUNES).map((c) => `
            <span class="commune-pill" style="background:${c.bg};color:${c.text};"><span class="dot" style="background:${c.dot}"></span>${c.label}</span>
          `).join('')}
        </div>
      </div>
    `;
    contentEl.querySelectorAll('[data-dsvc]').forEach((b) => {
      b.onclick = () => {
        const s = b.dataset.dsvc;
        state.durations[s] = Math.min(240, Math.max(45, state.durations[s] + Number(b.dataset.delta)));
        render();
      };
    });
  }

  function renderAgenda() {
    const filtered = state.agendaFilter
      ? state.appointments.filter((a) => a.commune === state.agendaFilter)
      : state.appointments;
    const bannerApt = state.lastBookedId ? state.appointments.find((a) => a.id === state.lastBookedId) : null;

    contentEl.innerHTML = `
      <div class="segmented">
        <button type="button" class="seg-btn active" data-seg="AGENDA">📅 Semaine</button>
        <button type="button" class="seg-btn" data-seg="CLIENTS">☰ Mes clientes</button>
      </div>
      <div class="week-bar">
        <button type="button" id="w-prev" class="week-arrow" aria-label="Semaine précédente">‹</button>
        <span class="week-label">${weekLabel()}</span>
        <button type="button" id="w-next" class="week-arrow" aria-label="Semaine suivante">›</button>
      </div>
      <div class="filters-scroll">
        ${Object.values(COMMUNES).map((c) => {
          const sel = state.agendaFilter === c.id;
          return `
            <button type="button" class="filter-pill" data-cfilter="${c.id}" style="background:${sel ? c.dot : c.bg};color:${sel ? '#fff' : c.text};">
              <span class="dot" style="background:${sel ? '#fff' : c.dot}"></span>${c.label}
            </button>
          `;
        }).join('')}
      </div>
      ${bannerApt ? `
        <div class="honey-banner" style="align-items:center;justify-content:space-between;">
          <span><strong>Nouveau RDV ajouté :</strong> ${escapeHtml(bannerApt.name)} · ${COMMUNES[bannerApt.commune].label} (${formatMinutes(bannerApt.start)})</span>
          <button type="button" id="dismiss-banner" class="btn-ghost" style="padding:4px 8px;color:var(--honey-text);">✕</button>
        </div>
      ` : ''}
      ${state.weekOffset !== 0 ? `<p class="muted-note" style="font-style:italic;">Semaine de démonstration : les rendez-vous affichés restent ceux de la semaine type.</p>` : ''}
      ${WEEK_DAYS.map((day) => {
        const dayApts = filtered.filter((a) => a.dayId === day.id).sort((a, b) => a.start - b.start);
        if (state.agendaFilter && dayApts.length === 0) return '';
        const groups = {};
        dayApts.forEach((a) => {
          if (!groups[a.commune]) groups[a.commune] = [];
          groups[a.commune].push(a);
        });
        const keys = Object.keys(groups);
        const countLabel = dayApts.length === 0 ? 'Libre' : dayApts.length === 1 ? '1 rendez-vous' : `${dayApts.length} rendez-vous`;
        return `
          <div class="day-agenda-card">
            <div class="day-agenda-top">
              <h3>${day.fullLabel}</h3>
              <span class="day-count">${countLabel} ${keys.length === 1 ? `<span class="dot" style="width:12px;height:12px;background:${COMMUNES[keys[0]].dot}"></span>` : ''}</span>
            </div>
            ${dayApts.length === 0 ? `<p class="muted-note" style="font-style:italic;">Aucun rendez-vous prévu ce jour-là</p>` : keys.map((ck) => {
              const com = COMMUNES[ck];
              const list = groups[ck];
              return `
                <div style="display:flex;flex-direction:column;gap:6px;">
                  <span class="commune-sub" style="color:${com.text};"><span class="dot" style="width:8px;height:8px;background:${com.dot}"></span>(${com.label}${keys.length > 1 ? ` · ${list.length}` : ''})</span>
                  ${list.map((a) => `
                    <button type="button" class="apt-row ${a.isNew ? 'is-new' : ''}" data-open-client="${a.clientId}" style="background:${com.bg};">
                      <span class="apt-left">
                        <span class="apt-time" style="color:${com.text};">${formatMinutes(a.start)}</span>
                        <span class="apt-label">${escapeHtml(a.name)} — ${SERVICES[a.service].label}</span>
                      </span>
                      ${a.isNew ? '<span class="new-badge">Nouveau</span>' : `<span class="dur-badge">${formatDuration(a.dur)}</span>`}
                    </button>
                  `).join('')}
                </div>
              `;
            }).join('')}
          </div>
        `;
      }).join('')}
      <button type="button" id="to-client-btn" class="btn-primary">⇄ Passer en vue Cliente</button>
    `;

    contentEl.querySelectorAll('[data-seg]').forEach((b) => {
      b.onclick = () => { state.stylistTab = b.dataset.seg; render(); };
    });
    document.getElementById('w-prev').onclick = () => { state.weekOffset = Math.max(-1, state.weekOffset - 1); render(); };
    document.getElementById('w-next').onclick = () => { state.weekOffset = Math.min(1, state.weekOffset + 1); render(); };
    contentEl.querySelectorAll('[data-cfilter]').forEach((b) => {
      b.onclick = () => {
        const id = b.dataset.cfilter;
        state.agendaFilter = state.agendaFilter === id ? null : id;
        render();
      };
    });
    const dismissBtn = document.getElementById('dismiss-banner');
    if (dismissBtn) dismissBtn.onclick = () => { state.lastBookedId = null; render(); };
    contentEl.querySelectorAll('[data-open-client]').forEach((b) => {
      b.onclick = () => {
        state.activeClientId = b.dataset.openClient;
        state.activeFileTab = 'HISTORIQUE';
        render();
      };
    });
    document.getElementById('to-client-btn').onclick = () => { state.role = 'CLIENT'; render(); };
  }

  function renderClientsDirectory() {
    contentEl.innerHTML = `
      <div class="segmented">
        <button type="button" class="seg-btn" data-seg="AGENDA">📅 Semaine</button>
        <button type="button" class="seg-btn active" data-seg="CLIENTS">☰ Mes clientes</button>
      </div>
      <p class="muted-note">${state.clients.length} fiches clientes (données fictives)</p>
      ${state.clients.map((c) => {
        const com = COMMUNES[c.commune];
        return `
          <button type="button" class="client-row" data-open-client="${c.id}">
            <div class="grey-avatar" aria-label="Emplacement photo cliente">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor"><path d="M12 12c2.7 0 5-2.3 5-5s-2.3-5-5-5-5 2.3-5 5 2.3 5 5 5zm0 2c-3.3 0-10 1.7-10 5v3h20v-3c0-3.3-6.7-5-10-5z"/></svg>
            </div>
            <div style="flex:1;min-width:0;">
              <strong style="font-size:15px;">${escapeHtml(c.fullName)}</strong>
              <div style="margin:4px 0;"><span class="commune-pill" style="background:${com.bg};color:${com.text};"><span class="dot" style="background:${com.dot}"></span>${com.label}</span></div>
              <div class="muted-note" style="font-size:12px;">📅 Retouche : ${escapeHtml(c.touchUp)}</div>
            </div>
            <span style="color:var(--muted);font-size:20px;">›</span>
          </button>
        `;
      }).join('')}
      <button type="button" id="to-client-btn" class="btn-primary">⇄ Passer en vue Cliente</button>
    `;
    contentEl.querySelectorAll('[data-seg]').forEach((b) => {
      b.onclick = () => { state.stylistTab = b.dataset.seg; render(); };
    });
    contentEl.querySelectorAll('[data-open-client]').forEach((b) => {
      b.onclick = () => {
        state.activeClientId = b.dataset.openClient;
        state.activeFileTab = 'HISTORIQUE';
        render();
      };
    });
    document.getElementById('to-client-btn').onclick = () => { state.role = 'CLIENT'; render(); };
  }

  function renderClientFile() {
    const c = state.clients.find((x) => x.id === state.activeClientId);
    if (!c) { state.activeClientId = null; render(); return; }
    const com = COMMUNES[c.commune];

    const historyHtml = `
      <div>
        <h3 style="font-size:17px;margin-bottom:8px;">Historique des rendez-vous</h3>
        <div class="timeline-card">
          ${c.history.map((h, i) => `
            <div class="timeline-item">
              <div class="timeline-rail">
                <span class="timeline-dot" style="background:${h.upcoming ? COMMUNES[h.commune].dot : 'var(--plum-accent)'}"></span>
                ${i < c.history.length - 1 ? '<span class="timeline-line"></span>' : ''}
              </div>
              <div class="timeline-body">
                <div class="timeline-top">
                  <span>${escapeHtml(h.date)}</span>
                  <span style="color:var(--plum-accent);">${SERVICES[h.service].label}</span>
                </div>
                <div class="timeline-sub">Temps de pose : ${formatDuration(h.dur)} · Couleur : ${escapeHtml(h.color)}</div>
              </div>
            </div>
          `).join('')}
        </div>
      </div>
    `;

    const formulaRow = `
      <div class="two-col">
        <button type="button" class="info-box" data-edit="1">
          <div class="info-box-label">🎨 Formule couleur</div>
          <div class="info-box-value">${escapeHtml(c.formula)}</div>
        </button>
        <button type="button" class="info-box" data-edit="1">
          <div class="info-box-label">⏱ Temps de pose</div>
          <div class="info-box-value">${escapeHtml(c.processing)}</div>
        </button>
      </div>
    `;

    const notesBox = `
      <button type="button" class="notes-box" data-edit="1">
        <strong>📝 Notes</strong>
        <p style="font-size:14px;">${escapeHtml(c.notes || 'Aucune note enregistrée. Touchez pour ajouter.')}</p>
      </button>
    `;

    const touchUpBox = `
      <div class="peach-box">
        <div>
          <small>📅 Prochaine retouche conseillée</small>
          <strong>${escapeHtml(c.touchUp)}</strong>
        </div>
        <span style="font-size:20px;">🔔</span>
      </div>
    `;

    const photoSlots = `
      <div class="card">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>Photos Avant / Après</strong>
          <span class="muted-note" style="font-size:12px;">${escapeHtml(c.photoCaption)}</span>
        </div>
        <div class="photo-slots">
          <div class="grey-photo-slot"><span style="font-size:24px;">📷</span><strong>Avant</strong><span>Emplacement photo</span></div>
          <div class="grey-photo-slot"><span style="font-size:24px;">📷</span><strong>Après</strong><span>Emplacement photo</span></div>
        </div>
      </div>
    `;

    let tabBody = '';
    if (state.activeFileTab === 'HISTORIQUE') {
      tabBody = historyHtml + formulaRow + notesBox + touchUpBox;
    } else if (state.activeFileTab === 'DETAILS') {
      tabBody = formulaRow + photoSlots + `<div class="card"><strong>Secteur &amp; adresse (fictifs)</strong><span class="muted-note">${escapeHtml(c.neighborhood)}, ${com.label}</span></div>` + touchUpBox;
    } else {
      tabBody = notesBox + touchUpBox + `<div class="card"><strong>Modifier les informations techniques</strong><button type="button" class="btn-outlined" data-edit="1">✏️ Éditer formule, pose et notes</button></div>`;
    }

    contentEl.innerHTML = `
      <div class="profile-header">
        <div class="grey-avatar large" aria-label="Emplacement photo cliente">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor"><path d="M12 12c2.7 0 5-2.3 5-5s-2.3-5-5-5-5 2.3-5 5 2.3 5 5 5zm0 2c-3.3 0-10 1.7-10 5v3h20v-3c0-3.3-6.7-5-10-5z"/></svg>
        </div>
        <div class="profile-meta">
          <h2>${escapeHtml(c.fullName)}</h2>
          <div class="meta-line">📞 ${escapeHtml(c.phone)}</div>
          <div class="meta-line"><span class="dot" style="background:${com.dot}"></span> ${com.label}</div>
          <span class="loyalty-pill">⭐ ${escapeHtml(c.loyalty)}</span>
        </div>
      </div>
      <div class="segmented three">
        <button type="button" class="seg-btn ${state.activeFileTab === 'HISTORIQUE' ? 'active' : ''}" data-ftab="HISTORIQUE">Historique</button>
        <button type="button" class="seg-btn ${state.activeFileTab === 'DETAILS' ? 'active' : ''}" data-ftab="DETAILS">Détails</button>
        <button type="button" class="seg-btn ${state.activeFileTab === 'NOTES' ? 'active' : ''}" data-ftab="NOTES">Notes</button>
      </div>
      ${tabBody}
      <button type="button" id="back-agenda-btn" class="btn-primary">← Retour à l'agenda</button>
    `;

    contentEl.querySelectorAll('[data-ftab]').forEach((b) => {
      b.onclick = () => { state.activeFileTab = b.dataset.ftab; render(); };
    });
    contentEl.querySelectorAll('[data-edit]').forEach((b) => {
      b.onclick = openEditModal;
    });
    document.getElementById('back-agenda-btn').onclick = () => {
      state.activeClientId = null;
      render();
    };
  }

  function render() {
    renderHeaderAndNav();
    if (state.role === 'CLIENT') {
      if (state.clientTab === 'BOOKING') renderBooking();
      else renderServicesInfo();
    } else {
      if (state.activeClientId) renderClientFile();
      else if (state.stylistTab === 'AGENDA') renderAgenda();
      else renderClientsDirectory();
    }
  }

  render();
})();
