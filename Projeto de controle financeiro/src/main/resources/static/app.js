// Endereço da API REST que armazena os lançamentos no banco H2 do projeto.
const API_URL = "/api/lancamentos";
const GOAL_STORAGE_KEY = "meu-dinheiro-meta-mensal";

// Guarda os lançamentos carregados e o temporizador da mensagem de retorno.
let lancamentos = [];
let toastTimeout;

// Atalhos para os campos da pagina usados em mais de uma operacao.
const form = document.querySelector("#transaction-form");
const monthFilter = document.querySelector("#month-filter");
const transactionList = document.querySelector("#transaction-list");
const emptyState = document.querySelector("#empty-state");
const goalInput = document.querySelector("#goal-input");

// Monta a data local sem conversão de fuso horário.
function dataLocalISO(date = new Date()) {
    const ano = date.getFullYear();
    const mes = String(date.getMonth() + 1).padStart(2, "0");
    const dia = String(date.getDate()).padStart(2, "0");
    return `${ano}-${mes}-${dia}`;
}

// Formata valores numéricos de acordo com o padrão monetário brasileiro.
function moeda(valor) {
    return new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(valor);
}

// Converte YYYY-MM-DD para uma data legível sem deslocar o dia por fuso horário.
function dataLegivel(valor) {
    const [ano, mes, dia] = valor.split("-").map(Number);
    return new Intl.DateTimeFormat("pt-BR").format(new Date(ano, mes - 1, dia));
}

// Exibe uma confirmacao ou erro curto depois das acoes da pessoa.
function mostrarMensagem(texto, erro = false) {
    const toast = document.querySelector("#toast");
    toast.textContent = texto;
    toast.classList.toggle("error", erro);
    toast.classList.add("visible");
    window.clearTimeout(toastTimeout);
    toastTimeout = window.setTimeout(() => toast.classList.remove("visible"), 3200);
}

// Busca os lançamentos persistidos pelo backend e atualiza os indicadores e a tabela.
async function carregarLancamentos() {
    try {
        const resposta = await fetch(API_URL);
        if (!resposta.ok) throw new Error("Não foi possível carregar seus lançamentos.");
        lancamentos = await resposta.json();
        desenharPagina();
    } catch (erro) {
        mostrarMensagem(`${erro.message} Verifique se a aplicação está iniciada.`, true);
    }
}

// Soma os valores de um grupo de lançamentos, como receitas ou despesas.
function somar(registros, tipo) {
    return registros
        .filter((registro) => registro.tipo === tipo)
        .reduce((total, registro) => total + Number(registro.valor), 0);
}

// Calcula o resumo do mês escolhido, o saldo total e o progresso da meta.
function atualizarResumo() {
    const mesSelecionado = monthFilter.value;
    const desteMes = lancamentos.filter((item) => item.data.startsWith(mesSelecionado));
    const despesasMes = somar(desteMes, "DESPESA");
    const receitasMes = somar(desteMes, "RECEITA");
    const saldoMes = receitasMes - despesasMes;
    const saldoAcumulado = somar(lancamentos, "RECEITA") - somar(lancamentos, "DESPESA");
    const meta = Number(localStorage.getItem(GOAL_STORAGE_KEY)) || 0;
    const falta = Math.max(0, meta - saldoMes);
    const progresso = meta > 0 ? Math.min(100, Math.max(0, (saldoMes / meta) * 100)) : 0;

    document.querySelector("#month-expenses").textContent = moeda(despesasMes);
    document.querySelector("#total-balance").textContent = moeda(saldoAcumulado);
    document.querySelector("#month-balance").textContent = moeda(saldoMes);
    document.querySelector("#goal-remaining").textContent = meta > 0 ? moeda(falta) : moeda(0);
    document.querySelector("#goal-caption").textContent = meta > 0
        ? (falta === 0 ? "Meta atingida. Parabéns pela conquista!" : `Meta mensal: ${moeda(meta)}`)
        : "Defina uma meta de economia mensal";
    document.querySelector("#goal-progress").style.width = `${progresso}%`;
    document.querySelector("#expense-caption").textContent = `${desteMes.length} lançamento(s) no mês selecionado`;
}

// Cria uma celula de tabela com texto seguro, sem interpretar dados como HTML.
function criarCelula(texto, classe = "") {
    const celula = document.createElement("td");
    celula.textContent = texto;
    if (classe) celula.className = classe;
    return celula;
}

// Mostra os lançamentos do mês escolhido e adiciona ações de editar e excluir.
function atualizarTabela() {
    const registros = lancamentos
        .filter((item) => item.data.startsWith(monthFilter.value))
        .sort((a, b) => b.data.localeCompare(a.data) || b.id - a.id);

    transactionList.replaceChildren();
    document.querySelector("#transaction-count").textContent = `${registros.length} ${registros.length === 1 ? "registro" : "registros"}`;
    emptyState.classList.toggle("hidden", registros.length > 0);

    registros.forEach((item) => {
        const linha = document.createElement("tr");
        const descricao = criarCelula(item.descricao, "description-cell");
        descricao.title = item.descricao;
        linha.append(descricao);

        const categoria = criarCelula(item.categoria);
        const etiqueta = document.createElement("span");
        etiqueta.className = "category-pill";
        etiqueta.textContent = item.categoria;
        categoria.replaceChildren(etiqueta);
        linha.append(categoria, criarCelula(dataLegivel(item.data)));

        const valor = criarCelula(`${item.tipo === "RECEITA" ? "+" : "−"} ${moeda(Number(item.valor))}`, `amount-cell ${item.tipo === "RECEITA" ? "income" : "expense"}`);
        linha.append(valor);

        const acoes = document.createElement("td");
        const botoes = document.createElement("div");
        botoes.className = "row-actions";
        botoes.append(criarBotaoAcao("Editar", "edit", item.id, "✎"));
        botoes.append(criarBotaoAcao("Excluir", "delete", item.id, "×", "delete"));
        acoes.append(botoes);
        linha.append(acoes);
        transactionList.append(linha);
    });
}

// Prepara um botão da linha com a ação e o ID do lançamento correspondente.
function criarBotaoAcao(rotulo, acao, id, simbolo, classe = "") {
    const botao = document.createElement("button");
    botao.type = "button";
    botao.className = `icon-button ${classe}`.trim();
    botao.dataset.action = acao;
    botao.dataset.id = id;
    botao.setAttribute("aria-label", `${rotulo}: lançamento`);
    botao.title = rotulo;
    botao.textContent = simbolo;
    return botao;
}

// Atualiza juntos o resumo financeiro e os registros visíveis.
function desenharPagina() {
    atualizarResumo();
    atualizarTabela();
}

// Limpa o formulario e devolve a pagina ao modo de criacao.
function cancelarEdicao() {
    form.reset();
    document.querySelector("#transaction-id").value = "";
    document.querySelector("#date").value = dataLocalISO();
    document.querySelector("#form-title").textContent = "Adicionar lançamento";
    document.querySelector("#submit-button").innerHTML = "<span aria-hidden=\"true\">＋</span> Adicionar lançamento";
    document.querySelector("#cancel-edit").classList.add("hidden");
}

// Envia um novo lançamento (POST) ou salva alterações (PUT) pela API.
form.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const id = document.querySelector("#transaction-id").value;
    const payload = {
        descricao: document.querySelector("#description").value.trim(),
        valor: Number(document.querySelector("#amount").value),
        tipo: document.querySelector("#type").value,
        categoria: document.querySelector("#category").value.trim(),
        data: document.querySelector("#date").value
    };

    try {
        const resposta = await fetch(id ? `${API_URL}/${id}` : API_URL, {
            method: id ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        if (!resposta.ok) throw new Error("Confira os campos e tente novamente.");
        cancelarEdicao();
        await carregarLancamentos();
        mostrarMensagem(id ? "Lançamento atualizado com sucesso." : "Lançamento salvo com sucesso.");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
});

// Usa a data do registro escolhido para preencher o formulário de edição.
transactionList.addEventListener("click", async (evento) => {
    const botao = evento.target.closest("button[data-action]");
    if (!botao) return;
    const registro = lancamentos.find((item) => String(item.id) === botao.dataset.id);
    if (!registro) return;

    if (botao.dataset.action === "edit") {
        document.querySelector("#transaction-id").value = registro.id;
        document.querySelector("#description").value = registro.descricao;
        document.querySelector("#amount").value = registro.valor;
        document.querySelector("#type").value = registro.tipo;
        document.querySelector("#category").value = registro.categoria;
        document.querySelector("#date").value = registro.data;
        monthFilter.value = registro.data.slice(0, 7);
        document.querySelector("#form-title").textContent = "Editar lançamento";
        document.querySelector("#submit-button").innerHTML = "Salvar alterações";
        document.querySelector("#cancel-edit").classList.remove("hidden");
        desenharPagina();
        document.querySelector("#description").focus();
        return;
    }

    // Pede confirmacao para evitar excluir um registro por engano.
    if (!window.confirm(`Deseja excluir "${registro.descricao}"?`)) return;
    try {
        const resposta = await fetch(`${API_URL}/${registro.id}`, { method: "DELETE" });
        if (!resposta.ok) throw new Error("Não foi possível excluir o lançamento.");
        await carregarLancamentos();
        mostrarMensagem("Lançamento excluído.");
    } catch (erro) {
        mostrarMensagem(erro.message, true);
    }
});

// Cancela a edição sem alterar o registro salvo.
document.querySelector("#cancel-edit").addEventListener("click", cancelarEdicao);

// Atualiza os valores e a lista quando outro mês é selecionado.
monthFilter.addEventListener("change", desenharPagina);

// Guarda a meta no navegador, separada dos lançamentos persistidos pelo backend.
document.querySelector("#goal-form").addEventListener("submit", (evento) => {
    evento.preventDefault();
    const meta = Number(goalInput.value);
    if (!Number.isFinite(meta) || meta < 0) {
        mostrarMensagem("Informe uma meta válida.", true);
        return;
    }
    localStorage.setItem(GOAL_STORAGE_KEY, String(meta));
    desenharPagina();
    mostrarMensagem("Sua meta mensal foi salva.");
});

// Prepara a página com o mês e a data de hoje e recupera os dados do backend.
monthFilter.value = dataLocalISO().slice(0, 7);
document.querySelector("#date").value = dataLocalISO();
goalInput.value = localStorage.getItem(GOAL_STORAGE_KEY) || "";
carregarLancamentos();
