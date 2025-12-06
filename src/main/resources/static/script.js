// script.js (ES Module)

// -------- Config / API base --------
const BASE_URL = "http://localhost:8080/api/v1"; // ajuste se necessário

// IDs fixos
const FIXED_ESPEC_ID = 3;        // Psicologia
const FIXED_PROCED_ID = 1;       // Procedimento padrão
const FIXED_PROF_ID = 95;        // Renatta Santos (profissional logado)

// Qual parâmetro de busca usar por endpoint
const QUERY_PARAM = {
  pacientes: "prefix",
  profissionais: "prefix",
};

// Util — evita XSS ao inserir texto na tabela
const safe = (s = "") =>
  String(s).replace(/[&<>"'`]/g, (c) =>
    ({
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#39;",
      "`": "&#96;",
    }[c])
  );

// Como extrair ID e NOME de cada DTO (pacientes/profissionais)
function mapDto(dto) {
  const id =
    dto.id ??
    dto.idPaciente ??
    dto.idProfissional ??
    dto.idProfissio ??
    dto.codigo ??
    null;

  const nome =
    dto.nome ??
    dto.nomePaciente ??
    dto.nomeProfissional ??
    dto.nomePessoa ??
    dto.descricao ??
    dto.titulo ??
    "";

  return { id, nome };
}

// Chaves esperadas pelo seu POST de criação
const PAYLOAD_KEYS = {
  patientKey: "idPaciente",
  professionalKey: "idProfissio",
  dateKey: "dataProced",
  descriptionKey: "descrProntu",
};

// Util: debounce
function debounce(fn, delay = 300) {
  let t;
  return (...args) => {
    clearTimeout(t);
    t = setTimeout(() => fn(...args), delay);
  };
}

// Util: construir URL de busca
function buildSearchUrl(entity, term) {
  const qp = QUERY_PARAM[entity] || "q";
  const url = new URL(`${BASE_URL}/${entity}`);
  url.searchParams.set(qp, term);
  url.searchParams.set("size", "10");
  return url.toString();
}

// Fetch com abort entre digitações
function makeAbortableFetch() {
  let controller;
  return async (url) => {
    if (controller) controller.abort();
    controller = new AbortController();
    const res = await fetch(url, { signal: controller.signal });
    return res;
  };
}
const abortableFetch = makeAbortableFetch();

// Render do dropdown
function renderOptions(listEl, items) {
  listEl.innerHTML = "";
  items.forEach(({ id, nome }, i) => {
    const li = document.createElement("li");
    li.role = "option";
    li.className = "combo__option";
    li.id = `${listEl.id}__opt-${i}`;
    li.dataset.id = String(id ?? "");
    li.textContent = nome || "";
    listEl.appendChild(li);
  });
}

// -------- Combobox com busca na API (uso no cadastro de paciente) --------
function setupCombobox(comboEl, inputEl, listEl, hiddenIdEl, entity) {
  let activeIndex = -1;

  function open() {
    comboEl.setAttribute("aria-expanded", "true");
  }

  function close() {
    comboEl.setAttribute("aria-expanded", "false");
    activeIndex = -1;
    inputEl.removeAttribute("aria-activedescendant");
  }

  function move(delta) {
    const options = listEl.querySelectorAll(".combo__option");
    if (!options.length) return;
    activeIndex = (activeIndex + delta + options.length) % options.length;
    options.forEach((opt, i) =>
      opt.setAttribute("aria-selected", i === activeIndex ? "true" : "false")
    );
    const active = options[activeIndex];
    inputEl.setAttribute("aria-activedescendant", active.id);
    active.scrollIntoView({ block: "nearest" });
  }

  function choose(index) {
    const options = listEl.querySelectorAll(".combo__option");
    const opt = options[index];
    if (!opt) return;
    inputEl.value = opt.textContent ?? "";
    hiddenIdEl.value = opt.dataset.id ?? "";
    close();
  }

  // Clique
  listEl.addEventListener("click", (e) => {
    const item = e.target.closest(".combo__option");
    if (!item) return;
    const options = Array.from(listEl.querySelectorAll(".combo__option"));
    const idx = options.indexOf(item);
    choose(idx);
  });

  // Teclado
  inputEl.addEventListener("keydown", (e) => {
    if (e.key === "ArrowDown") {
      e.preventDefault();
      open();
      move(+1);
    } else if (e.key === "ArrowUp") {
      e.preventDefault();
      open();
      move(-1);
    } else if (e.key === "Enter") {
      if (comboEl.getAttribute("aria-expanded") === "true") {
        e.preventDefault();
        if (activeIndex >= 0) choose(activeIndex);
      }
    } else if (e.key === "Escape") {
      close();
    }
  });

  // Busca na API
  const doSearch = debounce(async (term) => {
    const clean = (term || "").trim();

    if (!clean) {
      renderOptions(listEl, []);
      close();
      return;
    }

    try {
      const url = buildSearchUrl(entity, clean);
      const res = await abortableFetch(url);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      const data = await res.json();
      let items = Array.isArray(data?.content)
        ? data.content.map(mapDto)
        : [];

      // se for o campo de FILTRO DE PACIENTE,
      // filtra para mostrar apenas pacientes que têm prontuário do ID 95
      if (inputEl.id === "filtroPaciente" && pacientesDoProf.length) {
        const idsPermitidos = new Set(pacientesDoProf.map((p) => String(p.id)));
        items = items.filter((it) => idsPermitidos.has(String(it.id)));
      }

      renderOptions(listEl, items);
      if (items.length) open();
      else close();
    } catch (err) {
      console.error(`[autocomplete ${entity}]`, err);
      renderOptions(listEl, []);
      close();
    }
  }, 300);

  inputEl.addEventListener("input", () => {
    hiddenIdEl.value = "";
    doSearch(inputEl.value);
  });

  inputEl.addEventListener("blur", () => setTimeout(close, 120));
}

// -------- Combobox LOCAL (estrutura auxiliar, se quiser no futuro) --------

// lista de pacientes que têm prontuário da Renatta (preenchida ao carregar a lista)
let pacientesDoProf = [];

function atualizarPacientesDoProf(listaProntuarios) {
  const map = new Map();
  for (const item of listaProntuarios) {
    const idPac = item.idPaciente;
    const nomePac = item.nomePaciente ?? "";
    if (idPac && !map.has(idPac)) {
      map.set(idPac, { id: idPac, nome: nomePac });
    }
  }
  pacientesDoProf = Array.from(map.values());
}

// carrega apenas a lista de pacientes do profissional 95
// (para o autocomplete do filtro)
async function carregarPacientesParaFiltro() {
  try {
    const res = await fetch(
      `${BASE_URL.replace(
        "/api/v1",
        ""
      )}/api/prontuarios-temporarios?idProfissio=${FIXED_PROF_ID}&size=200`
    );

    if (!res.ok) throw new Error(`HTTP ${res.status}`);

    const data = await res.json();
    const lista = Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data)
      ? data
      : [];

    atualizarPacientesDoProf(lista);
  } catch (err) {
    console.error(
      "[Filtro paciente] erro ao carregar pacientes do profissional:",
      err
    );
    pacientesDoProf = [];
  }
}

// --------- Helpers de data (CORRIGIDO) ---------
function formatDate(iso) {
  if (!iso) return "";

  // forçar tratar a data como LOCAL, não UTC
  const [ano, mes, dia] = iso.split("-");
  const d = new Date(Number(ano), Number(mes) - 1, Number(dia));

  if (Number.isNaN(d.getTime())) return iso;

  return d.toLocaleDateString("pt-BR");
}

// --------- Estado de edição ---------
let editingId = null;
let editingRow = null;

// ---------- LISTA DE TRATAMENTOS (PRONTUÁRIOS) ----------
async function carregarProntuarios() {
  const tbody = document.getElementById("tbodyProntuarios");
  if (!tbody) return;

  tbody.innerHTML = `<tr><td colspan="9">Carregando...</td></tr>`;

  try {
    // só prontuários do profissional 95 (Renatta)
    const res = await fetch(
      `${BASE_URL.replace(
        "/api/v1",
        ""
      )}/api/prontuarios-temporarios?idProfissio=${FIXED_PROF_ID}&size=50`
    );

    if (!res.ok) throw new Error(`HTTP ${res.status}`);

    const data = await res.json();

    const lista = Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data)
      ? data
      : [];

    tbody.innerHTML = "";

    if (!lista.length) {
      tbody.innerHTML = `<tr><td colspan="9">Nenhum tratamento cadastrado.</td></tr>`;
      return;
    }

    atualizarPacientesDoProf(lista);

    for (const item of lista) {
      const tr = document.createElement("tr");
      const status = (item.statusAprovacao ?? "").toUpperCase();
      const isReprovado = status === "REPROVADO";

      tr.dataset.id = item.id ?? "";
      tr.dataset.idPaciente = item.idPaciente ?? "";
      tr.dataset.dataProced = item.dataProced ?? "";
      tr.dataset.descrProntu = item.descrProntu ?? "";
      tr.dataset.autoPacVisu = item.autoPacVisu ?? "";
      tr.dataset.statusAprovacao = item.statusAprovacao ?? "";
      tr.dataset.nomePaciente = item.nomePaciente ?? "";

      const dataProcedFmt = formatDate(item.dataProced);
      const dataDecisaoFmt = formatDate(item.dataDecisao);

      tr.innerHTML = `
        <td data-col="paciente">${safe(item.nomePaciente ?? "")}</td>
        <td>${safe(dataProcedFmt)}</td>
        <td data-col="descricao">${safe(item.descrProntu ?? "")}</td>
        <td data-col="autorizacao">${safe(item.autoPacVisu ?? "")}</td>
        <td data-col="status">${safe(item.statusAprovacao ?? "")}</td>
        <td>${safe(item.nomeSupervisor ?? "")}</td>
        <td>${safe(item.motivoReprovacao ?? "")}</td>
        <td>${safe(dataDecisaoFmt)}</td>
        <td>
          ${
            isReprovado
              ? '<button type="button" class="btn btn--small btn-edit">Editar</button>'
              : ""
          }
        </td>
      `;
      tbody.appendChild(tr);

      const btnEdit = tr.querySelector(".btn-edit");
      if (btnEdit) {
        btnEdit.addEventListener("click", () => prepararEdicao(tr));
      }
    }
  } catch (err) {
    console.error("[Prontuários] erro ao listar:", err);
    tbody.innerHTML = `<tr><td colspan="9">Erro ao carregar tratamentos.</td></tr>`;
  }
}

// ---- entrar em modo edição de uma linha REPROVADA ----
function prepararEdicao(tr) {
  const form = document.getElementById("prontuarioForm");
  const pacienteInput = document.getElementById("pacienteInput");
  const pacienteIdHidden = document.getElementById("pacienteId");
  const dataInput = document.getElementById("dataInput");
  const descInput = document.getElementById("descInput");
  const autopacCheckbox = document.getElementById("autopacCheckbox");
  const statusEl = document.getElementById("formStatus");

  if (!form || !pacienteInput || !pacienteIdHidden || !dataInput || !descInput)
    return;

  document
    .querySelectorAll("#tbodyProntuarios tr")
    .forEach((r) => r.classList.remove("tr-editando"));

  tr.classList.add("tr-editando");

  editingId = Number(tr.dataset.id || 0) || null;
  editingRow = tr;

  pacienteInput.value = tr.dataset.nomePaciente || "";
  pacienteIdHidden.value = "";
  dataInput.value = tr.dataset.dataProced || "";
  descInput.value = tr.dataset.descrProntu || "";

  const auto = (tr.dataset.autoPacVisu || "").toUpperCase();
  autopacCheckbox.checked = auto === "SIM";

  pacienteInput.disabled = true;
  dataInput.disabled = true;
  autopacCheckbox.disabled = true;

  if (statusEl) {
    statusEl.textContent =
      "Editando apenas a descrição. Ao salvar, o status volta para PENDENTE.";
    statusEl.className = "status feedback";
  }
}

// ---- limpar modo edição ----
function limparEdicao() {
  editingId = null;
  editingRow = null;

  document
    .querySelectorAll("#tbodyProntuarios tr")
    .forEach((r) => r.classList.remove("tr-editando"));

  const pacienteInput = document.getElementById("pacienteInput");
  const dataInput = document.getElementById("dataInput");
  const autopacCheckbox = document.getElementById("autopacCheckbox");

  if (pacienteInput) pacienteInput.disabled = false;
  if (dataInput) dataInput.disabled = false;
  if (autopacCheckbox) autopacCheckbox.disabled = false;
}

// ---- Filtros (paciente + autorização + status) ----
async function aplicarFiltrosLista() {
  const inputPac = document.getElementById("filtroPaciente");
  const hiddenPacId = document.getElementById("filtroPacienteId");
  const selectAuth = document.getElementById("filtroAutorizacao");
  const selectStatus = document.getElementById("filtroStatus");

  const q = (inputPac?.value || "").trim().toLowerCase();
  const filtroIdPaciente = hiddenPacId?.value.trim() || "";
  const authFilter = (selectAuth?.value || "ALL").toUpperCase();
  const statusFilter = (selectStatus?.value || "ALL").toUpperCase();

  // 🔄 Sempre recarrega do back-end antes de aplicar filtros,
  // para pegar status atualizados (incluindo APROVADO)
  await carregarProntuarios();

  const tbody = document.getElementById("tbodyProntuarios");
  if (!tbody) return;

  const linhas = tbody.querySelectorAll("tr[data-id]");
  if (!linhas.length) return;

  for (const tr of linhas) {
    const pacienteText =
      tr.querySelector("td[data-col='paciente']")?.textContent
        .toLowerCase()
        .trim() ?? "";
    const authText =
      tr.querySelector("td[data-col='autorizacao']")?.textContent
        .toUpperCase()
        .trim() ?? "";
    const statusText =
      tr.querySelector("td[data-col='status']")?.textContent
        .toUpperCase()
        .trim() ?? "";
    const rowIdPaciente = tr.dataset.idPaciente || "";

    let show = true;

    // 1) Some imediatamente da lista tudo que estiver APROVADO
    if (statusText === "APROVADO") {
      tr.style.display = "none";
      continue;
    }

    // 2) Filtro por paciente (ID selecionado)
    if (filtroIdPaciente && rowIdPaciente !== filtroIdPaciente) {
      show = false;
    }

    // 3) Filtro por texto (nome do paciente), só se não tiver ID selecionado
    if (show && !filtroIdPaciente && q && !pacienteText.includes(q)) {
      show = false;
    }

    // 4) Filtro por autorização (SIM/NÃO/ALL)
    if (show && authFilter !== "ALL" && authFilter !== authText) {
      show = false;
    }

    // 5) Filtro por status (PENDENTE/REPROVADO/ALL — APROVADO já foi oculto)
    if (show && statusFilter !== "ALL" && statusFilter !== statusText) {
      show = false;
    }

    tr.style.display = show ? "" : "none";
  }
}

// Inicialização
function init() {
  // Autocomplete do PACIENTE (form de cadastro, busca na API)
  const pacienteCombo = {
    combo: document.querySelector("#pacienteInput")?.closest(".combo"),
    input: document.getElementById("pacienteInput"),
    list: document.getElementById("pacienteListbox"),
    hidden: document.getElementById("pacienteId"),
    entity: "pacientes",
  };

  if (
    pacienteCombo.combo &&
    pacienteCombo.input &&
    pacienteCombo.list &&
    pacienteCombo.hidden
  ) {
    pacienteCombo.combo.setAttribute("aria-expanded", "false");
    setupCombobox(
      pacienteCombo.combo,
      pacienteCombo.input,
      pacienteCombo.list,
      pacienteCombo.hidden,
      pacienteCombo.entity
    );
  }

  // Autocomplete do PACIENTE no filtro (via API, mas filtrando por pacientesDoProf)
  const filtroPacCombo = {
    combo: document.querySelector("#filtroPaciente")?.closest(".combo"),
    input: document.getElementById("filtroPaciente"),
    list: document.getElementById("filtroPacienteListbox"),
    hidden: document.getElementById("filtroPacienteId"),
    entity: "pacientes",
  };

  if (
    filtroPacCombo.combo &&
    filtroPacCombo.input &&
    filtroPacCombo.list &&
    filtroPacCombo.hidden
  ) {
    filtroPacCombo.combo.setAttribute("aria-expanded", "false");
    setupCombobox(
      filtroPacCombo.combo,
      filtroPacCombo.input,
      filtroPacCombo.list,
      filtroPacCombo.hidden,
      filtroPacCombo.entity
    );
  }

  // carrega em memória a lista de pacientes do ID 95 para o filtro
  carregarPacientesParaFiltro();

  // Garante que o hidden do profissional tem o ID fixo
  const profHidden = document.getElementById("profId");
  if (profHidden) {
    profHidden.value = String(FIXED_PROF_ID);
  }

  // Data default = hoje
    const dataInput = document.getElementById("dataInput");
    if (dataInput) {
      const hoje = new Date();
      hoje.setMinutes(hoje.getMinutes() - hoje.getTimezoneOffset());
      const hojeStr = hoje.toISOString().slice(0, 10);

      // valor padrão = hoje
      dataInput.value = hojeStr;

      // trava calendário para NÃO permitir nem antes, nem depois de hoje
      dataInput.min = hojeStr;
      dataInput.max = hojeStr;

      // impede digitação manual
      dataInput.readOnly = true;
    }


  const form = document.getElementById("prontuarioForm");
  const statusEl = document.getElementById("formStatus");

  if (!form) return;

  const btnCancelarEdicao = document.getElementById("btnCancelarEdicao");
  if (btnCancelarEdicao) {
    btnCancelarEdicao.addEventListener("click", () => {
      limparEdicao();
      if (statusEl) {
        statusEl.textContent = "";
        statusEl.className = "status feedback";
      }
    });
  }

  form.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (statusEl) {
      statusEl.textContent = "";
      statusEl.className = "status feedback";
    }

    const idPaciente = document.getElementById("pacienteId").value.trim();
    const data = document.getElementById("dataInput").value;
    const desc = document.getElementById("descInput").value.trim();

    const idProf = FIXED_PROF_ID;

    const autorizado =
      document.getElementById("autopacCheckbox")?.checked ?? false;

    if (data) {
      const hoje = new Date();
      hoje.setHours(0, 0, 0, 0);

      const selecionada = new Date(data + "T00:00:00");

      if (selecionada > hoje) {
        if (statusEl) {
          statusEl.textContent = "Não é permitido selecionar data futura.";
          statusEl.classList.add("status--err");
        }
        return;
      }
    }

    if (!data || !desc) {
      if (statusEl) {
        statusEl.textContent = "Preencha todos os campos.";
        statusEl.classList.add("status--err");
      }
      return;
    }

    if (!editingId && !idPaciente) {
      if (statusEl) {
        statusEl.textContent = "Selecione o paciente.";
        statusEl.classList.add("status--err");
      }
      return;
    }

    try {
      if (editingId) {
        // UPDATE: só descrição e status volta para PENDENTE
        const payloadUpdate = {
          dataProced: data,
          descrProntu: desc,
          statusAprovacao: "PENDENTE",
        };

        const res = await fetch(
          `${BASE_URL.replace(
            "/api/v1",
            ""
          )}/api/prontuarios-temporarios/${editingId}`,
          {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payloadUpdate),
          }
        );

        if (!res.ok) {
          const body = await res.text().catch(() => "");
          throw new Error(`Falha ao atualizar (HTTP ${res.status}) ${body}`);
        }

        await res.json().catch(() => ({}));

        if (statusEl) {
          statusEl.textContent =
            "Alteração salva. O status voltou para PENDENTE.";
          statusEl.classList.add("status--ok");
        }

        form.reset();
        limparEdicao();

          if (dataInput) {
                  const hoje = new Date();
                  hoje.setMinutes(hoje.getMinutes() - hoje.getTimezoneOffset());
                  const hojeStr = hoje.toISOString().slice(0, 10);

                  dataInput.value = hojeStr;
                  dataInput.min = hojeStr;
                  dataInput.max = hojeStr;
                  dataInput.readOnly = true;
                }

        // NÃO recarrega a tabela aqui
        await carregarPacientesParaFiltro(); // só atualiza lista de pacientes do filtro
      } else {
        // CREATE: novo prontuário
        const payloadCreate = {
          [PAYLOAD_KEYS.patientKey]: Number(idPaciente),
          [PAYLOAD_KEYS.professionalKey]: Number(idProf),
          idEspec: FIXED_ESPEC_ID,
          idProced: FIXED_PROCED_ID,
          [PAYLOAD_KEYS.dateKey]: data,
          [PAYLOAD_KEYS.descriptionKey]: desc,
          autoPacVisu: autorizado ? 2 : 1,
        };

        const res = await fetch(
          `${BASE_URL.replace("/api/v1", "")}/api/prontuarios-temporarios`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payloadCreate),
          }
        );

        if (!res.ok) {
          const body = await res.text().catch(() => "");
          throw new Error(`Falha ao salvar (HTTP ${res.status}) ${body}`);
        }

        await res.json().catch(() => ({}));

        if (statusEl) {
          statusEl.textContent = "Prontuário salvo com sucesso.";
          statusEl.classList.add("status--ok");
        }

        form.reset();

          if (dataInput) {
                  const hoje = new Date();
                  hoje.setMinutes(hoje.getMinutes() - hoje.getTimezoneOffset());
                  const hojeStr = hoje.toISOString().slice(0, 10);

                  dataInput.value = hojeStr;
                  dataInput.min = hojeStr;
                  dataInput.max = hojeStr;
                  dataInput.readOnly = true;
                }

        // NÃO recarrega a tabela aqui
        await carregarPacientesParaFiltro(); // garante que o novo paciente entra no filtro
      }
    } catch (err) {
      console.error(err);
      if (statusEl) {
        statusEl.textContent = "Erro ao salvar.";
        statusEl.classList.add("status--err");
      }
    }
  });

  const btnAplicar = document.getElementById("btnAplicarFiltros");
  if (btnAplicar) {
    btnAplicar.addEventListener("click", () => {
      aplicarFiltrosLista();
    });
  }

  // não carrega a tabela automaticamente
}

document.addEventListener("DOMContentLoaded", init);
