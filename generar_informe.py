#!/usr/bin/env python3
"""
MyMoney - Análisis de movimientos bancarios
Santander (SAN) + ING
Genera un informe HTML interactivo con Chart.js usando la nueva taxonomía de categorías
"""

import xlrd
import json
import re
import os
from datetime import datetime, date
from collections import defaultdict

# ─────────────────────────────────────────────
# Helpers
# ─────────────────────────────────────────────

def parse_date_str(s):
    """DD/MM/YYYY o YYYY-MM-DD → date"""
    if not s: return None
    s = str(s).strip()
    for fmt in ["%d/%m/%Y", "%Y-%m-%d %H:%M:%S", "%Y-%m-%d"]:
        try:
            return datetime.strptime(s, fmt).date()
        except Exception:
            continue
    return None

def xlrd_date_to_date(val, wb):
    """Número de serie Excel → date"""
    try:
        t = xlrd.xldate_as_tuple(float(val), wb.datemode)
        return date(t[0], t[1], t[2])
    except Exception:
        return None

def fmt_amount(s):
    try:
        return float(str(s).replace(".", "").replace(",", ".").replace(" ", "").replace("EUR", ""))
    except Exception:
        return 0.0

# ─────────────────────────────────────────────
# Categorización Jerárquica
# ─────────────────────────────────────────────

CAT_RULES_SANTANDER = [
    (r"nomina", "💰 Ingresos > 💼 Nómina y Salario"),
    (r"amazon|fnac|ebay|aliexpress|pccomponentes|cewe", "👤 Personal Tino > 🛍️ Compras Personales"),
    (r"restaurante|rest\.|mcdonalds|100 montaditos|glovo|deliveroo|just.?eat|uber\s*eat|starbucks|cafeter|mrsnack|perretxico", "👤 Personal Tino > 🍽️ Restaurantes y Cafés"),
    (r"uber\s*\*trip|cabify|renfe|metro|bus|taxi", "🏡 Conjunto > 🚗 Vehículo y Transporte"),
    (r"paypal", "👤 Personal Tino > 🛍️ Compras Personales"),
    (r"netflix|spotify|hbo|disney|apple|amazon\s*prime|fsc fitness|fitness|gimnasio", "👤 Personal Tino > 🎬 Ocio y Hobbies"),
    (r"taxdown|seguro|caser|seguros", "🏡 Conjunto > 🏛️ Seguros e Impuestos"),
    (r"prestamo|liquidacion del contrato|liquidacion periodica", "🏡 Conjunto > 🏠 Vivienda (Hipoteca/Alquiler)"),
    (r"tgss|cotizacion|seg.?soc", "🏡 Conjunto > 🏛️ Seguros e Impuestos"),
    (r"transferencia.*myinvestor|inversion|renta 4|coinbase|crypto", "🔄 Traspasos > 📈 Inversiones"),
    (r"transferencia.*ahorro|ahorro|hucha", "🔄 Traspasos > 🐷 Ahorro"),
    (r"transferencia.*ing|ing direct|traspaso a ing|hernandez-gil alonso|agustin hernandez|mis cuentas|traspaso entre cuentas|bizum a favor de carla", "🔄 Traspasos > 🔄 Transferencias Propias"),
    (r"bizum de|bizum recibido", "💰 Ingresos > 📈 Otros Ingresos"),
    (r"bizum a favor de|bizum enviado", "👤 Personal Tino > ❓ Otros Gastos"),
    (r"supermercado|alcampo|mercadona|carrefour|lidl|dia |aldi|eroski|consum", "🏡 Conjunto > 🛒 Supermercado y Despensa"),
    (r"farmacia|medicament|clinica|medico|dentista|optica", "👤 Personal Tino > ❓ Otros Gastos"),
    (r"mayoral|chicco|prenatal|juguettoys|toy planet|lego", "👦 Nico > 🧸 Juguetes y Ocio"),
    (r"zara|h&m|primark|corte ingles|mango", "👤 Personal Tino > 👕 Ropa y Cuidado"),
    (r"gasolina|combustible|repsol|bp |cepsa", "🏡 Conjunto > 🚗 Vehículo y Transporte"),
    (r"luz|electricidad|gas natural|agua |iberdrol|endesa|naturgy", "🏡 Conjunto > 🔌 Suministros"),
    (r"telefon|movil|orange|movistar|vodafone|yoigo|jazztel", "🏡 Conjunto > 🔌 Suministros"),
]

ING_CAT_MAP = {
    "Alimentación": "🏡 Conjunto > 🛒 Supermercado y Despensa",
    "Supermercados y alimentación": "🏡 Conjunto > 🛒 Supermercado y Despensa",
    "Restaurantes y bares": "🏡 Conjunto > 🍽️ Restaurantes en Familia",
    "Cafeterías y restaurantes": "🏡 Conjunto > 🍽️ Restaurantes en Familia",
    "Compras": "🏡 Conjunto > 🛍️ Compras Compartidas",
    "Compras (otros)": "🏡 Conjunto > 🛍️ Compras Compartidas",
    "Vehículo y transporte": "🏡 Conjunto > 🚗 Vehículo y Transporte",
    "Gasolina y combustible": "🏡 Conjunto > 🚗 Vehículo y Transporte",
    "Salud": "🏡 Conjunto > ❓ Otros Gastos",
    "Nómina": "💰 Ingresos > 💼 Nómina y Salario",
    "Transferencias": "🔄 Traspasos > 🔄 Transferencias Propias",
    "Otros ingresos": "💰 Ingresos > 📈 Otros Ingresos",
    "Otros gastos": "🏡 Conjunto > ❓ Otros Gastos",
    "Ingreso Bizum": "💰 Ingresos > 📈 Otros Ingresos",
    "Gasto Bizum": "🏡 Conjunto > ❓ Otros Gastos",
    "Ocio": "🏡 Conjunto > ❓ Otros Gastos",
    "Viajes y vacaciones": "🏡 Conjunto > ❓ Otros Gastos",
    "Cultura y educación": "🏡 Conjunto > ❓ Otros Gastos",
    "Telecomunicaciones": "🏡 Conjunto > 🔌 Suministros",
    "Hogar": "🏡 Conjunto > 🏠 Vivienda (Hipoteca/Alquiler)",
    "Seguros": "🏡 Conjunto > 🏛️ Seguros e Impuestos",
}

def categorize_san(concepto):
    c = concepto.lower()
    # 1. Tiendas de niños
    if any(x in c for x in ["mayoral", "chicco", "prenatal", "toy planet", "juguet", "colegio"]):
        if "colegio" in c or "ampa" in c:
            return "👦 Nico > 📚 Colegio y Educación"
        if "ropa" in c or "calzado" in c or any(x in c for x in ["mayoral", "chicco", "prenatal"]):
            return "👦 Nico > 👕 Ropa y Calzado"
        return "👦 Nico > 🧸 Juguetes y Ocio"
        
    # 2. Reglas generales
    for pattern, cat in CAT_RULES_SANTANDER:
        if re.search(pattern, c): return cat
    return "👤 Personal Tino > ❓ Otros Gastos"

def categorize_ing(cat_r, sub_r, desc):
    c = desc.lower()
    # 1. Tiendas de niños
    if any(x in c for x in ["mayoral", "chicco", "prenatal", "toy planet", "juguet", "colegio"]):
        if "colegio" in c or "ampa" in c:
            return "👦 Nico > 📚 Colegio y Educación"
        if "ropa" in c or "calzado" in c or any(x in c for x in ["mayoral", "chicco", "prenatal"]):
            return "👦 Nico > 👕 Ropa y Calzado"
        return "👦 Nico > 🧸 Juguetes y Ocio"

    # 2. Ropa y Amazon en la cuenta conjunta de ING
    if "ropa" in (sub_r or "").lower() or "ropa" in (cat_r or "").lower() or any(x in c for x in ["zara", "h&m", "mango", "primark", "decathlon"]):
        return "🏡 Conjunto > 👕 Ropa y Calzado"
        
    if "amazon" in c or "aliexpress" in c or "ebay" in c:
        return "🏡 Conjunto > 🛍️ Compras Compartidas"

    # 3. Mapeo estándar de ING
    for key in [sub_r, cat_r]:
        if key and key.strip() in ING_CAT_MAP: return ING_CAT_MAP[key.strip()]
        
    # 4. Fallback por descripción
    if "bizum recibido" in c or "bizum de" in c: return "💰 Ingresos > 📈 Otros Ingresos"
    if "bizum enviado" in c or "bizum a favor de" in c: return "🏡 Conjunto > ❓ Otros Gastos"
    
    return "🏡 Conjunto > ❓ Otros Gastos"

# ─────────────────────────────────────────────
# Lectura de Archivos
# ─────────────────────────────────────────────

def read_santander(filename):
    wb = xlrd.open_workbook(filename)
    sheet = wb.sheet_by_name("Movimientos")
    transactions = []
    for i in range(8, sheet.nrows):
        fecha_str = str(sheet.cell_value(i, 0)).strip()
        concepto  = str(sheet.cell_value(i, 2)).strip()
        importe_s = str(sheet.cell_value(i, 3)).strip()
        if not fecha_str or not importe_s or fecha_str == "FECHA OPERACIÓN":
            continue
        fecha   = parse_date_str(fecha_str)
        importe = fmt_amount(importe_s)
        if fecha is None or importe == 0.0:
            continue
        categoria = categorize_san(concepto)
        transactions.append({
            "fecha":     fecha.isoformat(),
            "cuenta":    "Santander",
            "concepto":  concepto,
            "importe":   importe,
            "categoria": categoria,
            "subcategoria": "",
        })
    return transactions

def read_ing(filename):
    wb = xlrd.open_workbook(filename)
    sheet = wb.sheet_by_name("Movimientos")
    transactions = []
    for i in range(4, sheet.nrows):
        fecha_val    = sheet.cell_value(i, 0)
        categoria_r  = str(sheet.cell_value(i, 1)).strip()
        subcategoria = str(sheet.cell_value(i, 2)).strip()
        descripcion  = str(sheet.cell_value(i, 3)).strip()
        importe_s    = str(sheet.cell_value(i, 5)).strip()
        if not fecha_val or not importe_s:
            continue
        if isinstance(fecha_val, float):
            fecha = xlrd_date_to_date(fecha_val, wb)
        else:
            fecha = parse_date_str(str(fecha_val))
        if fecha is None:
            continue
        importe = fmt_amount(importe_s)
        if importe == 0.0:
            continue
        categoria = categorize_ing(categoria_r, subcategoria, descripcion)
        transactions.append({
            "fecha":        fecha.isoformat(),
            "cuenta":       "ING",
            "concepto":     descripcion,
            "importe":      importe,
            "categoria":    categoria,
            "subcategoria": subcategoria,
        })
    return transactions

# ─────────────────────────────────────────────
# Búsqueda y Unificación de Ficheros
# ─────────────────────────────────────────────

def get_latest_balance_santander(files):
    # Buscar el más reciente por fecha de modificación o contenido
    for f in sorted(files, reverse=True):
        try:
            wb = xlrd.open_workbook(f)
            sheet = wb.sheet_by_name("Movimientos")
            saldo_raw = str(sheet.cell_value(3, 3)).replace("EUR", "").strip()
            return float(saldo_raw.replace(".", "").replace(",", "."))
        except Exception:
            continue
    return 0.0

def get_latest_balance_ing(files):
    # Buscar el más reciente y leer la columna de saldo
    for f in sorted(files, reverse=True):
        try:
            wb = xlrd.open_workbook(f)
            sheet = wb.sheet_by_name("Movimientos")
            for i in range(4, sheet.nrows):
                s = str(sheet.cell_value(i, 6)).strip()
                if s and s != "":
                    try:
                        return float(s.replace(",", "."))
                    except Exception:
                        pass
        except Exception:
            continue
    return 0.0

# Buscar todos los excels de Santander e ING en el root y en historico
root_files = [f for f in os.listdir(".") if f.endswith(".xls")]
hist_files = [os.path.join("historico", f) for f in os.listdir("historico") if f.endswith(".xls")] if os.path.exists("historico") else []
all_files = root_files + hist_files

san_files = [f for f in all_files if "SAN" in f.upper()]
ing_files = [f for f in all_files if "ING" in f.upper()]

print(f"Archivos Santander detectados: {san_files}")
print(f"Archivos ING detectados: {ing_files}")

# Procesar y unificar transacciones con deduplicación por huella
all_tx = []
seen_txs = set()

for f in san_files:
    try:
        txs = read_santander(f)
        for tx in txs:
            fingerprint = f"{tx['fecha']}|{tx['concepto'].lower()}|{tx['importe']:.2f}|Santander"
            if fingerprint not in seen_txs:
                seen_txs.add(fingerprint)
                all_tx.append(tx)
    except Exception as e:
        print(f"Error procesando {f}: {e}")

for f in ing_files:
    try:
        txs = read_ing(f)
        for tx in txs:
            fingerprint = f"{tx['fecha']}|{tx['concepto'].lower()}|{tx['importe']:.2f}|ING"
            if fingerprint not in seen_txs:
                seen_txs.add(fingerprint)
                all_tx.append(tx)
    except Exception as e:
        print(f"Error procesando {f}: {e}")

all_tx.sort(key=lambda x: x["fecha"])
print(f"Total movimientos unificados sin duplicados: {len(all_tx)}")

# Obtener saldos más recientes
saldo_san = get_latest_balance_santander(san_files)
saldo_ing = get_latest_balance_ing(ing_files)
print(f"Saldo Santander: {saldo_san:.2f} EUR")
print(f"Saldo ING: {saldo_ing:.2f} EUR")

# ── Calcular resúmenes por categoría ──────────────────────────────────────────
cat_gastos  = defaultdict(float)
cat_ingresos = defaultdict(float)

for tx in all_tx:
    cat = tx["categoria"]
    amt = tx["importe"]
    if amt > 0:
        cat_ingresos[cat] += amt
    else:
        cat_gastos[cat] += abs(amt)

# ── Resumen mensual Ingresos vs Gastos ────────────────────────────────────────
monthly = defaultdict(lambda: {"ingresos": 0.0, "gastos": 0.0})
for tx in all_tx:
    ym = tx["fecha"][:7]  # YYYY-MM
    if tx["importe"] > 0:
        monthly[ym]["ingresos"] += tx["importe"]
    else:
        monthly[ym]["gastos"] += abs(tx["importe"])

months_sorted = sorted(monthly.keys())
monthly_labels   = [m for m in months_sorted]
monthly_ingresos = [round(monthly[m]["ingresos"], 2) for m in months_sorted]
monthly_gastos   = [round(monthly[m]["gastos"], 2) for m in months_sorted]

# ── Totales ────────────────────────────────────────────────────────────────────
total_ingresos = sum(tx["importe"] for tx in all_tx if tx["importe"] > 0)
total_gastos   = sum(abs(tx["importe"]) for tx in all_tx if tx["importe"] < 0)
total_ahorro   = total_ingresos - total_gastos

# ── Gastos por categoría (excluyendo transferencias/inversiones/ahorro) ──
EXCLUDE_FROM_GASTOS_CHART = {
    "🔄 Traspasos > 🐷 Ahorro", "🔄 Traspasos > 📈 Inversiones", "🔄 Traspasos > 🔄 Transferencias Propias"
}
cat_gastos_chart = {k: v for k, v in cat_gastos.items() if k not in EXCLUDE_FROM_GASTOS_CHART}

# Ordenar por importe desc
gastos_sorted = sorted(cat_gastos_chart.items(), key=lambda x: x[1], reverse=True)
gastos_labels  = [g[0] for g in gastos_sorted]
gastos_values  = [round(g[1], 2) for g in gastos_sorted]

# ── Ingresos por categoría ──────────────────────────────────────────────────
ingresos_sorted = sorted(cat_ingresos.items(), key=lambda x: x[1], reverse=True)
ingresos_labels = [g[0] for g in ingresos_sorted]
ingresos_values = [round(g[1], 2) for g in ingresos_sorted]

# ── Datos para la tabla de transacciones ─────────────────────────────────────
tx_table = sorted(all_tx, key=lambda x: x["fecha"], reverse=True)

# ── Generar HTML interactivo ───────────────────────────────────────────────────

html_template = f"""<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MyMoney - Análisis Financiero</title>
    <!-- Tailwind CSS -->
    <script src="https://cdn.tailwindcss.com"></script>
    <script>
        tailwind.config = {{
            darkMode: 'class',
            theme: {{
                extend: {{
                    colors: {{
                        primary: '#3b82f6',
                        secondary: '#10b981',
                        darkBg: '#111827',
                        darkCard: '#1f2937'
                    }}
                }}
            }}
        }}
    </script>
    <!-- Chart.js -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');
        body {{ font-family: 'Inter', sans-serif; }}
        .glass {{
            background: rgba(255, 255, 255, 0.7);
            backdrop-filter: blur(10px);
            -webkit-backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.18);
        }}
        .dark .glass {{
            background: rgba(31, 41, 55, 0.7);
            border: 1px solid rgba(55, 65, 81, 0.5);
        }}
    </style>
</head>
<body class="bg-gray-50 dark:bg-darkBg text-gray-800 dark:text-gray-200 transition-colors duration-200 pt-8 pb-16">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <!-- Header -->
        <div class="flex justify-between items-center mb-8">
            <div>
                <h1 class="text-3xl font-extrabold tracking-tight text-gray-900 dark:text-white">MyMoney</h1>
                <p class="mt-1 text-sm text-gray-500 dark:text-gray-400">Análisis interactivo de finanzas personales (Santander + ING)</p>
            </div>
            <!-- Dark Mode Toggle -->
            <button onclick="toggleDarkMode()" class="p-2 rounded-lg bg-gray-200 dark:bg-gray-700 text-gray-800 dark:text-gray-200 focus:outline-none">
                <svg id="theme-toggle-dark-icon" class="w-5 h-5 hidden" fill="currentColor" viewBox="0 0 20 20"><path d="M17.293 13.293A8 8 0 016.707 2.707a8.001 8.001 0 1010.586 10.586z"></path></svg>
                <svg id="theme-toggle-light-icon" class="w-5 h-5 hidden" fill="currentColor" viewBox="0 0 20 20"><path d="M10 2a1 1 0 011 1v1a1 1 0 11-2 0V3a1 1 0 011-1zm4 8a4 4 0 11-8 0 4 4 0 018 0zm-.464 4.95l.707.707a1 1 0 001.414-1.414l-.707-.707a1 1 0 00-1.414 1.414zm2.12-10.607a1 1 0 010 1.414l-.706.707a1 1 0 11-1.414-1.414l.707-.707a1 1 0 011.414 0zM17 11a1 1 0 100-2h-1a1 1 0 100 2h1zm-7 4a1 1 0 011 1v1a1 1 0 11-2 0v-1a1 1 0 011-1zM5.05 6.464A1 1 0 106.46 5.05l-.707-.707a1 1 0 00-1.414 1.414l.707.707zm1.414 8.486l-.707.707a1 1 0 01-1.414-1.414l.707-.707a1 1 0 011.414 1.414zM4 11a1 1 0 100-2H3a1 1 0 000 2h1z" fill-rule="evenodd" clip-rule="evenodd"></path></svg>
            </button>
        </div>

        <!-- KPI Grid -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <p class="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Saldo Santander</p>
                <p class="mt-2 text-3xl font-bold text-blue-600 dark:text-blue-400">{saldo_san:,.2f} €</p>
            </div>
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <p class="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Saldo ING</p>
                <p class="mt-2 text-3xl font-bold text-emerald-600 dark:text-emerald-400">{saldo_ing:,.2f} €</p>
            </div>
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <p class="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Saldo Total Neto</p>
                <p class="mt-2 text-3xl font-bold text-gray-950 dark:text-white">{(saldo_san + saldo_ing):,.2f} €</p>
            </div>
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <p class="text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">Ahorro Neto Periodo</p>
                <p class="mt-2 text-3xl font-bold text-emerald-500 dark:text-emerald-400">{total_ahorro:,.2f} €</p>
            </div>
        </div>

        <!-- Charts Grid -->
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-8">
            <!-- Gastos vs Ingresos Mensuales -->
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <h3 class="text-lg font-bold mb-4">Evolución Mensual</h3>
                <div class="h-80">
                    <canvas id="monthlyChart"></canvas>
                </div>
            </div>
            <!-- Distribución de Gastos -->
            <div class="p-6 rounded-xl glass shadow-sm dark:glass">
                <h3 class="text-lg font-bold mb-4">Distribución de Gastos (Consumo)</h3>
                <div class="h-80 flex justify-center">
                    <canvas id="expensesChart"></canvas>
                </div>
            </div>
        </div>

        <!-- Transactions Table -->
        <div class="p-6 rounded-xl glass shadow-sm dark:glass">
            <h3 class="text-lg font-bold mb-4">Movimientos Recientes</h3>
            <div class="overflow-x-auto max-h-96 overflow-y-auto">
                <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-700">
                    <thead class="bg-gray-100 dark:bg-gray-800 sticky top-0">
                        <tr>
                            <th class="px-4 py-3 text-left text-xs font-semibold uppercase tracking-wider">Fecha</th>
                            <th class="px-4 py-3 text-left text-xs font-semibold uppercase tracking-wider">Cuenta</th>
                            <th class="px-4 py-3 text-left text-xs font-semibold uppercase tracking-wider">Categoría</th>
                            <th class="px-4 py-3 text-left text-xs font-semibold uppercase tracking-wider">Concepto</th>
                            <th class="px-4 py-3 text-right text-xs font-semibold uppercase tracking-wider">Importe</th>
                        </tr>
                    </thead>
                    <tbody class="divide-y divide-gray-200 dark:divide-gray-700">
"""

for tx in tx_table:
    color = "text-emerald-600 dark:text-emerald-400" if tx["importe"] > 0 else "text-rose-600 dark:text-rose-400"
    sign = "+" if tx["importe"] > 0 else ""
    ac_badge = "bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-300" if tx["cuenta"] == "Santander" else "bg-emerald-100 text-emerald-800 dark:bg-emerald-900/30 dark:text-emerald-300"
    html_template += f"""
                    <tr class="hover:bg-gray-50/50 dark:hover:bg-gray-800/30">
                        <td class="px-4 py-3 whitespace-nowrap text-sm">{tx['fecha']}</td>
                        <td class="px-4 py-3 whitespace-nowrap text-sm"><span class="px-2 py-0.5 rounded-full text-xs font-medium {ac_badge}">{tx['cuenta']}</span></td>
                        <td class="px-4 py-3 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">{tx['categoria']}</td>
                        <td class="px-4 py-3 text-sm truncate max-w-xs" title="{tx['concepto']}">{tx['concepto']}</td>
                        <td class="px-4 py-3 whitespace-nowrap text-sm text-right font-semibold {color}">{sign}{tx['importe']:.2f} €</td>
                    </tr>"""

html_template += f"""
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <script>
        // Dark Mode Logic
        if (localStorage.theme === 'dark' || (!('theme' in localStorage) && window.matchMedia('(prefers-color-scheme: dark)').matches)) {{
            document.documentElement.classList.add('dark');
            document.getElementById('theme-toggle-light-icon').classList.remove('hidden');
        }} else {{
            document.documentElement.classList.remove('dark');
            document.getElementById('theme-toggle-dark-icon').classList.remove('hidden');
        }}

        function toggleDarkMode() {{
            const isDark = document.documentElement.classList.toggle('dark');
            localStorage.theme = isDark ? 'dark' : 'light';
            document.getElementById('theme-toggle-light-icon').classList.toggle('hidden');
            document.getElementById('theme-toggle-dark-icon').classList.toggle('hidden');
        }}

        // Monthly Evolution Chart
        const ctxMonthly = document.getElementById('monthlyChart').getContext('2d');
        new Chart(ctxMonthly, {{
            type: 'bar',
            data: {{
                labels: {json.dumps(monthly_labels)},
                datasets: [
                    {{
                        label: 'Ingresos (€)',
                        data: {json.dumps(monthly_ingresos)},
                        backgroundColor: 'rgba(16, 185, 129, 0.65)',
                        borderColor: 'rgb(16, 185, 129)',
                        borderWidth: 1
                    }},
                    {{
                        label: 'Gastos (€)',
                        data: {json.dumps(monthly_gastos)},
                        backgroundColor: 'rgba(239, 68, 68, 0.65)',
                        borderColor: 'rgb(239, 68, 68)',
                        borderWidth: 1
                    }}
                ]
            }},
            options: {{
                responsive: true,
                maintainAspectRatio: false,
                scales: {{
                    y: {{ beginAtZero: true }}
                }}
            }}
        }});

        // Expenses Pie Chart
        const ctxExpenses = document.getElementById('expensesChart').getContext('2d');
        new Chart(ctxExpenses, {{
            type: 'doughnut',
            data: {{
                labels: {json.dumps(gastos_labels)},
                datasets: [{{
                    data: {json.dumps(gastos_values)},
                    backgroundColor: [
                        '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', 
                        '#ec4899', '#06b6d4', '#14b8a6', '#f43f5e', '#a855f7', 
                        '#6b7280'
                    ],
                    borderWidth: 1
                }}]
            }},
            options: {{
                responsive: true,
                maintainAspectRatio: false,
                plugins: {{
                    legend: {{ position: 'right' }}
                }}
            }}
        }});
    </script>
</body>
</html>
"""

with open("informe_financiero.html", "w", encoding="utf-8") as f:
    f.write(html_template)
print("\n¡Informe financiero HTML interactivo generado con éxito en 'informe_financiero.html'!")

if __name__ == "__main__":
    pass
