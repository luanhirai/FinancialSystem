"use client";

import { useState, useEffect } from "react";
import { authFetch } from "@/lib/api";
import "./ecommerce.css";
import Sidebar from "../components/page";

export default function EcommercePage() {
  const [ecommerces, setEcommerces] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingEcommerce, setEditingEcommerce] = useState(null);
  const [form, setForm] = useState({
    name: "",
    rate: "",
    fixed_rate: ""
  });
  const [error, setError] = useState("");
  const [ruleEcommerce, setRuleEcommerce] = useState(null);
  const [feeRules, setFeeRules] = useState([]);
  const [editingRuleId, setEditingRuleId] = useState(null);
  const emptyRule = { name: "", minPrice: "", maxPrice: "", minWeightGrams: "", maxWeightGrams: "", rate: "", fixedRate: "", priority: "0" };
  const [ruleDraft, setRuleDraft] = useState(emptyRule);
  const [ruleError, setRuleError] = useState("");

  useEffect(() => { fetchEcommerces(); }, []);

  const fetchEcommerces = async () => {
    const res = await authFetch("/ecommerce");
    const text = await res.text();
    const data = text ? JSON.parse(text) : [];
    setEcommerces(data);
  };

  const openCreate = () => {
    setEditingEcommerce(null);
    setForm({
      name: "",
      rate: "",
      fixed_rate: ""
    });
    setError("");
    setIsModalOpen(true);
  };

  const openEdit = (ecommerce) => {
    setEditingEcommerce(ecommerce);
    setForm({ name: ecommerce.name, rate: ecommerce.rate, fixed_rate: ecommerce.fixed_rate });
    setError("");
    setIsModalOpen(true);
  };

  const handleSave = async () => {
    const url = editingEcommerce
      ? `/ecommerce/editEcommerce?id=${editingEcommerce.id}`
      : "/ecommerce";
    const method = editingEcommerce ? "PUT" : "POST";

    if (form.rate < 0 || form.fixed_rate < 0) { 
      setError("Erro ao salvar ecommerce."); 
      return; 
    }

    try {
      const res = await authFetch(url, {
        method,
        body: JSON.stringify(form),
      });

      if (!res.ok) { setError("Erro ao salvar ecommerce."); return; }
      setIsModalOpen(false);
      fetchEcommerces();
    } catch {
      setError("Erro ao conectar com o servidor.");
    }
  };

  const handleDelete = async (id) => {
  const confirmDelete = window.confirm("⚠️ Tem certeza que deseja excluir?\nEssa ação não pode ser desfeita.");

    if (!confirmDelete) 
      return;

    const res = await authFetch(`/ecommerce/${id}`, { 
      method: "DELETE" 
    });

    if (!res.ok) {
      alert("Não é possível deletar o ecommerce, há produtos vinculados.");
      return;
    }

    fetchEcommerces();
  };

  const openRules = async (ecommerce) => {
    setRuleEcommerce(ecommerce); setRuleError(""); setEditingRuleId(null);
    try {
      const response = await authFetch(`/ecommerce/${ecommerce.id}/fee-rules`);
      if (!response.ok) throw new Error(await response.text());
      const rules = await response.json(); setFeeRules(rules);
      setRuleDraft({ ...emptyRule, priority: String(rules.length) });
    } catch (err) { setRuleError(err.message || "Nao foi possivel carregar as regras."); }
  };

  const saveRule = async (event) => {
    event.preventDefault(); setRuleError("");
    const body = Object.fromEntries(Object.entries(ruleDraft).map(([key, value]) => [key,
      key === "name" ? value : value === "" ? null : ["minWeightGrams", "maxWeightGrams", "priority"].includes(key) ? Number.parseInt(value, 10) : Number(value)]));
    try {
      const response = await authFetch(`/ecommerce/${ruleEcommerce.id}/fee-rules${editingRuleId ? `/${editingRuleId}` : ""}`, { method: editingRuleId ? "PUT" : "POST", body: JSON.stringify(body) });
      if (!response.ok) throw new Error(await response.text());
      const saved = await response.json();
      setFeeRules(current => (editingRuleId ? current.map(rule => rule.id === saved.id ? saved : rule) : [...current, saved]).sort((a, b) => a.priority - b.priority || a.id - b.id));
      setEditingRuleId(null); setRuleDraft({ ...emptyRule, priority: String(feeRules.length + (editingRuleId ? 0 : 1)) });
    } catch (err) { setRuleError(err.message || "Nao foi possivel salvar a regra."); }
  };

  const editRule = (rule) => {
    setEditingRuleId(rule.id);
    setRuleDraft(Object.fromEntries(Object.keys(emptyRule).map(key => [key, rule[key] ?? ""])));
  };

  const deleteRule = async (id) => {
    try {
      const response = await authFetch(`/ecommerce/${ruleEcommerce.id}/fee-rules/${id}`, { method: "DELETE" });
      if (!response.ok) throw new Error(await response.text());
      setFeeRules(current => current.filter(rule => rule.id !== id));
      if (editingRuleId === id) { setEditingRuleId(null); setRuleDraft(emptyRule); }
    } catch (err) { setRuleError(err.message || "Nao foi possivel excluir a regra."); }
  };

  return (
    <div className="dashboard-layout">
      <Sidebar />

      <main className="main-content">
        <header className="content-header">
          <div className="header-title">
            <h1>Ecommerces</h1>
            <p>Gerencie as plataformas de ecommerce cadastradas.</p>
          </div>
          <div className="header-actions">
            <button className="btn-primary" onClick={openCreate}>+ Novo Ecommerce</button>
          </div>
        </header>

        <section className="stats-grid">
          <div className="stat-card glass animate-fade-in">
            <p className="stat-label">Total de Ecommerces</p>
            <h3 className="stat-value">{ecommerces.length}</h3>
          </div>
        </section>

        <section className="content-section glass animate-fade-in">
          <div className="table-responsive">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Regras de taxa</th>
                  <th>Nome</th>
                  <th>Taxa(Percentual)</th>
                  <th>Taxa Fixa</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {ecommerces.map((e) => (
                  <tr key={e.id}>
                    <td style={{ color: "var(--text-muted)" }}>#{e.id}</td>
                    <td><button className="btn-edit" onClick={() => openRules(e)}>Configurar regras</button></td>
                    <td><strong>{e.name}</strong></td>
                    <td><strong>{e.rate}</strong></td>
                    <td><strong>{e.fixed_rate}</strong></td>
                    <td>
                      <div className="action-buttons">
                        <button className="btn-edit" onClick={() => openEdit(e)}>Editar</button>
                        <button className="btn-delete" onClick={() => handleDelete(e.id)}>Excluir</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
        {ruleEcommerce && <section className="content-section glass animate-fade-in fee-rules-panel">
          <div className="section-header"><div><h2>Regras de taxa: {ruleEcommerce.name}</h2><p>As regras são avaliadas por prioridade (menor número primeiro). Os limites incluem os valores inicial e final.</p></div><button className="btn-cancel" onClick={() => setRuleEcommerce(null)}>Fechar</button></div>
          <form className="fee-rule-form" onSubmit={saveRule}>
            <div className="form-group"><label>Nome da regra</label><input required value={ruleDraft.name} onChange={e => setRuleDraft({ ...ruleDraft, name: e.target.value })} /></div>
            <div className="form-group"><label>Preço mínimo (R$)</label><input type="number" min="0" step="0.01" value={ruleDraft.minPrice} onChange={e => setRuleDraft({ ...ruleDraft, minPrice: e.target.value })} /></div>
            <div className="form-group"><label>Preço máximo (R$)</label><input type="number" min="0" step="0.01" value={ruleDraft.maxPrice} onChange={e => setRuleDraft({ ...ruleDraft, maxPrice: e.target.value })} /></div>
            <div className="form-group"><label>Peso mínimo (g)</label><input type="number" min="0" step="1" value={ruleDraft.minWeightGrams} onChange={e => setRuleDraft({ ...ruleDraft, minWeightGrams: e.target.value })} /></div>
            <div className="form-group"><label>Peso máximo (g)</label><input type="number" min="0" step="1" value={ruleDraft.maxWeightGrams} onChange={e => setRuleDraft({ ...ruleDraft, maxWeightGrams: e.target.value })} /></div>
            <div className="form-group"><label>Taxa percentual (%)</label><input required type="number" min="0" step="0.01" value={ruleDraft.rate} onChange={e => setRuleDraft({ ...ruleDraft, rate: e.target.value })} /></div>
            <div className="form-group"><label>Taxa fixa por unidade (R$)</label><input required type="number" min="0" step="0.01" value={ruleDraft.fixedRate} onChange={e => setRuleDraft({ ...ruleDraft, fixedRate: e.target.value })} /></div>
            <div className="form-group"><label>Prioridade</label><input required type="number" min="0" step="1" value={ruleDraft.priority} onChange={e => setRuleDraft({ ...ruleDraft, priority: e.target.value })} /></div>
            <div className="fee-rule-actions"><button className="btn-primary" type="submit">{editingRuleId ? "Salvar regra" : "Adicionar regra"}</button>{editingRuleId && <button className="btn-cancel" type="button" onClick={() => { setEditingRuleId(null); setRuleDraft(emptyRule); }}>Cancelar edição</button>}</div>
          </form>
          {ruleError && <p className="error-message">{ruleError}</p>}
          <div className="table-responsive"><table><thead><tr><th>Prioridade</th><th>Regra</th><th>Condições</th><th>Cobrança</th><th>Ações</th></tr></thead><tbody>
            {feeRules.map(rule => <tr key={rule.id}><td>{rule.priority}</td><td>{rule.name}</td><td>{rule.minPrice ?? "*"} a {rule.maxPrice ?? "*"} R$; {rule.minWeightGrams ?? "*"} a {rule.maxWeightGrams ?? "*"} g</td><td>{rule.rate}% + R$ {Number(rule.fixedRate).toFixed(2)} / unidade</td><td><div className="action-buttons"><button className="btn-edit" onClick={() => editRule(rule)}>Editar</button><button className="btn-delete" onClick={() => deleteRule(rule.id)}>Excluir</button></div></td></tr>)}
            {!feeRules.length && <tr><td colSpan="5">Sem regras. O cálculo usa as taxas base do ecommerce.</td></tr>}
          </tbody></table></div>
        </section>}
      </main>

      {isModalOpen && (
        <div className="modal-overlay" onClick={() => setIsModalOpen(false)}>
          <div className="modal glass" onClick={(e) => e.stopPropagation()}>
            <h2>{editingEcommerce ? "Editar Ecommerce" : "Novo Ecommerce"}</h2>
            <div className="form-group">
              <label>Nome</label>
              <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Nome do ecommerce" />
            </div>
            <div className="form-group">
              <label>Taxa percentual</label>
              <input value={form.rate} onChange={(e) => setForm({ ...form, rate: e.target.value })} placeholder="Taxa percentual" />
            </div>
            <div className="form-group">
              <label>Taxa fixa do ecommerce</label>
              <input value={form.fixed_rate} onChange={(e) => setForm({ ...form, fixed_rate: e.target.value })} placeholder="Taxa fixa do ecommerce" />
            </div>
            {error && <p className="error-message">{error}</p>}
            <div className="modal-actions">
              <button className="btn-cancel" onClick={() => setIsModalOpen(false)}>Cancelar</button>
              <button className="btn-primary" onClick={handleSave}>Salvar</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
