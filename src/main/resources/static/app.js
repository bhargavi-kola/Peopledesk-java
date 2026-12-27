"use strict";
const $ = (id) => document.getElementById(id);
const editor = $("editor");
const form = $("employee-form");
const labels = { ACTIVE: "Active", ON_LEAVE: "On leave", INACTIVE: "Inactive" };
const fields = ["name", "email", "department", "jobTitle", "joiningDate", "status"];
let requestVersion = 0;
let debounce;

async function api(path = "", options = {}) {
  const response = await fetch("/api/employees" + path, { ...options, headers: { "Content-Type": "application/json" } });
  if (!response.ok) {
    let problem = {};
    try { problem = await response.json(); } catch {}
    throw new Error([problem.message || ("Request failed (" + response.status + ")"), ...Object.entries(problem.fields || {}).map(([key, val]) => key + ": " + val)].join("\n"));
  }
  return response.status === 204 ? null : response.json();
}
function cell(row, content) {
  let td = row.insertCell();
  td.textContent = content;
  return td;
}
function render(records) {
  $("total").textContent = records.length;
  $("active").textContent = records.filter(e => e.status === "ACTIVE").length;
  $("leave").textContent = records.filter(e => e.status === "ON_LEAVE").length;
  $("departments").textContent = new Set(records.map(e => e.department.toLocaleLowerCase())).size;
  $("employees").replaceChildren();
  for (const employee of records) {
    const row = $("employees").insertRow();
    const person = row.insertCell();
    const name = document.createElement("strong");
    name.textContent = employee.name;
    const email = document.createElement("small");
    email.textContent = employee.email;
    person.append(name, email);
    cell(row, employee.department);
    cell(row, employee.jobTitle);
    cell(row, employee.joiningDate);
    const status = row.insertCell();
    const badge = document.createElement("span");
    badge.className = "badge " + employee.status.toLowerCase();
    badge.textContent = labels[employee.status] || employee.status;
    status.append(badge);
    const actions = row.insertCell();
    for (const [caption, style, fn] of [["Edit", "secondary", () => openEditor(employee)], ["Delete", "danger", () => remove(employee)]]) {
      const button = document.createElement("button");
      button.type = "button"; button.className = style; button.textContent = caption;
      button.setAttribute("aria-label", caption + " " + employee.name);
      button.addEventListener("click", fn);
      actions.append(button);
    }
  }
  $("message").textContent = records.length ? records.length + " matching employee record" + (records.length === 1 ? "." : "s.") : "No matching employees. Change your filters or add a record.";
}
async function refresh() {
  const thisRequest = ++requestVersion;
  $("message").textContent = "Loading records…";
  const params = new URLSearchParams();
  if ($("search").value.trim()) params.set("search", $("search").value.trim());
  if ($("filter").value) params.set("status", $("filter").value);
  try {
    const records = await api("?" + params);
    if (thisRequest !== requestVersion) return;
    render(records);
  } catch (err) {
    if (thisRequest !== requestVersion) return;
    render([]);
    $("message").textContent = err.message;
  }
}
function localDate() {
  const now = new Date();
  return [now.getFullYear(), String(now.getMonth() + 1).padStart(2, "0"), String(now.getDate()).padStart(2, "0")].join("-");
}
function openEditor(record) {
  form.reset();
  $("form-error").textContent = "";
  $("employee-id").value = record?.id || "";
  $("form-title").textContent = record ? "Edit employee" : "Add employee";
  $("save").disabled = false;
  $("joiningDate").max = localDate();
  $("joiningDate").value = localDate();
  if (record) for (const field of fields) $(field).value = record[field] || "";
  editor.showModal();
}
async function remove(record) {
  if (!confirm("Delete employee " + record.name + "? This cannot be undone.")) return;
  try {
    await api("/" + record.id, { method: "DELETE" });
    await refresh();
  } catch (err) { $("message").textContent = err.message; }
}
form.addEventListener("submit", async (event) => {
  event.preventDefault();
  $("save").disabled = true;
  $("form-error").textContent = "";
  const id = $("employee-id").value;
  const body = Object.fromEntries(fields.map(field => [field, $(field).value.trim()]));
  try {
    await api(id ? "/" + id : "", { method: id ? "PUT" : "POST", body: JSON.stringify(body) });
    editor.close();
    await refresh();
  } catch (err) { $("form-error").textContent = err.message; }
  finally { $("save").disabled = false; }
});
for (const id of ["cancel", "close-editor"]) $(id).addEventListener("click", () => editor.close());
$("new-employee").addEventListener("click", () => openEditor());
$("search").addEventListener("input", () => { clearTimeout(debounce); debounce = setTimeout(refresh, 180); });
$("filter").addEventListener("change", refresh);
refresh();
