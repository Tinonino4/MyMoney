import csv
import re
import unicodedata

def clean_concept(text, comment=""):
    # Combine description and comment if comment is present
    if comment:
        combined = f"{text} {comment}"
    else:
        combined = text
        
    # Convert to uppercase
    c = combined.upper().strip()
    
    # Normalize accents
    c = "".join(x for x in unicodedata.normalize('NFD', c) if unicodedata.category(x) != 'Mn')
    
    # Replace characters like ¥ or similar if present (e.g. ESPA¥A -> ESPANA)
    c = c.replace('¥', 'N')
    c = c.replace('Ï', 'I')
    
    # Remove extra spaces
    c = re.sub(r'\s+', ' ', c)
    
    # Remove card/commission suffixes from Santander
    c = re.sub(r',\s*TARJETA\s+\d+\s+,\s*COMISION\s+[\d,.]+', '', c)
    c = re.sub(r',\s*TARJ\.\s*:\s*\*?\d+', '', c)
    c = re.sub(r'\s+TARJ\.\s*:\s*\*?\d+', '', c)
    c = re.sub(r'\s*\.\.PAN:\d+\.', '', c)
    c = re.sub(r'\s+PAN:\d+\.', '', c)
    
    # Remove dates in format DD/MM/YYYY or similar
    c = re.sub(r'\b\d{2}/\d{2}/\d{4}\b', '', c)
    
    # Remove time if present
    c = re.sub(r'\b\d{2}:\d{2}\b', '', c)
    
    # Strip any trailing comma/dot/space before regex matches
    c = c.strip(",. ")

    # Strip everything starting with "CONCEPTO"
    c = re.sub(r'\bCONCEPTO:?\b.*$', '', c).strip(",. ")

    # Check for specific mappings first
    if "MERCADONA" in c:
        return "MERCADONA"
    if "AHORRAMAS" in c or "GRUPO SUP AHORR" in c:
        return "AHORRAMAS"
    if "ALDI" in c:
        return "ALDI"
    if "CARREF" in c:
        return "CARREFOUR"
    if "DIA RETAIL" in c or c.startswith("DIA ") or "DIA ESPANA" in c:
        return "DIA"
    if "AMAZON" in c:
        return "AMAZON"
    if "PAYPAL" in c:
        return "PAYPAL"
    if "GLOVO" in c:
        return "GLOVO"
    if "TEMU" in c:
        return "TEMU"
    if "DECATHLON" in c:
        return "DECATHLON"
    if "DISNEY" in c:
        return "DISNEY PLUS"
    if "PEPE MOBILE" in c or "PEPEPHONE" in c or "PEPEPHONE" in c or "PEPE MOBILE" in c:
        return "PEPEPHONE"
    if "NATURGY" in c:
        return "NATURGY"
    if "IBERDROLA" in c:
        return "IBERDROLA"
    if "INDEXA" in c:
        return "INDEXA CAPITAL"
    if "COMERCIALIZADORA REGULADA" in c:
        return "COMERCIALIZADORA REGULADA GAS & POWER"
    if "ZAZUAR" in c:
        return "ZAZUAR SCM"
    if "POZA DE LA SAL" in c:
        return "C.P. POZA DE LA SAL"
    if "LILIANA BOSTAN" in c or "BOSTAN --- LILIANA" in c:
        return "LILIANA BOSTAN"
    if "TGSS" in c:
        return "TGSS LILIANA BOSTAN" if "BOSTAN" in c else "TGSS"
    if "NOMINA" in c:
        return "NOMINA"
    if "PRESTAMO" in c:
        return "PRESTAMO"
    if "CAJERO" in c:
        return "CAJERO"
    if "CASER" in c:
        return "CASER SEGUROS"
    if "QUALITAS AUTO" in c:
        return "QUALITAS AUTO"
    if "COCOLISO" in c:
        return "COCOLISO"
    if "GINOS" in c:
        return "GINOS"
    if "EL GALLITO DEL CORRAL" in c:
        return "EL GALLITO DEL CORRAL"
    if "LA BOUTIQUE DE LA CARNE" in c:
        return "LA BOUTIQUE DE LA CARNE"
    if "LA POLLERIA DE AZAHARA" in c:
        return "LA POLLERIA DE AZAHARA"
    if "FERCAMAR" in c:
        return "FERCAMAR"
    if "FRUTAS Y VERDURAS DIEGO" in c:
        return "FRUTAS Y VERDURAS DIEGO"
    if "NATULIM" in c:
        return "NATULIM"
    if "M H OUTLET" in c:
        return "M H OUTLET"
    if "METODO CURLY" in c:
        return "METODO CURLY"
    if "GRUPO PLAZA 1" in c:
        return "GRUPO PLAZA 1"
    if "POKIDDO" in c:
        return "POKIDDO"
    if "PALACIO DEL POLLO" in c:
        return "PALACIO DEL POLLO"
    if "BAR ALCOEVA" in c:
        return "BAR ALCOEVA"
    if "BAR LA RESERVA" in c:
        return "BAR LA RESERVA"
    if "HUGE BANG THERAPY" in c:
        return "HUGE BANG THERAPY"
    if "EDUCIONA" in c:
        return "EDUCIONA"
    if "COLEGIO NUEVA CASTILLA" in c:
        return "COLEGIO NUEVA CASTILLA"
    if "CHARCUTERIA EMILIO" in c or "CHARCUTERIA EMI" in c:
        return "CHARCUTERIA EMILIO"
    if "ALIMENTACION LIN" in c:
        return "ALIMENTACION LIN"
    if "VITAMINA JOTA" in c:
        return "VITAMINA JOTA"
    if "GRANOLETTA" in c:
        return "GRANOLETTA"
    if "CAFETERIA LOS PERALES" in c:
        return "CAFETERIA LOS PERALES"
    if "IGNACIO VIDAL MARTINEZ" in c:
        return "IGNACIO VIDAL MARTINEZ"
    if "BRASIL SEVILLA" in c:
        return "BRASIL SEVILLA"
    if "POLLERIA D ESCUDERO" in c or "POLLERIA ESCUDERO" in c:
        return "POLLERIA ESCUDERO"
    if "CARNICAS ALONSO" in c:
        return "CARNICAS ALONSO"
    if "RESTAURANTE AGORA" in c or "RESTAURANTE AGO" in c:
        return "RESTAURANTE AGORA"
    if "PRIMARK" in c:
        return "PRIMARK"
    if "EL CORTE INGLES" in c:
        return "EL CORTE INGLES"
    if "LIZ ROCIO PEREIRA VERA" in c:
        return "LIZ ROCIO PEREIRA VERA"
    if "LA TABERNA DE BUSTAR" in c:
        return "LA TABERNA DE BUSTAR"
    if "MARTINUCA" in c:
        return "LA MARTINUCA"
    if "MADNUM" in c:
        return "MADNUM"
    if "DON DISFRAZ" in c:
        return "DON DISFRAZ"
    if "MCDONALD" in c or "MCIDONALD" in c:
        return "MCDONALDS"
    if "100 MONTADITOS" in c:
        return "100 MONTADITOS"
    if "TRAMAS" in c:
        return "TRAMAS"
    if "PANADERIA JUAN SANZ" in c:
        return "PANADERIA JUAN SANZ"
    if "EL MOLAR" in c:
        return "E.S. EL MOLAR"
    if "RESTAURANTE PLAZA" in c:
        return "RESTAURANTE PLAZA"
    if "EXPPADRECLARET" in c:
        return "EXPPADRECLARET"
    if "LA ESPIGA ARTESANA" in c:
        return "LA ESPIGA ARTESANA"
    if "CARRERA INFANTIL" in c:
        return "CARRERA INFANTIL"
    if "TRASGU" in c:
        return "TRASGU"
    if "AMORDMADRE" in c:
        return "AMORDMADRE"
    if "LOLI ENCURTIDOS" in c:
        return "LOLI ENCURTIDOS"
    if "CINESA" in c:
        return "CINESA"
    if "PANOD" in c:
        return "PANOD"
    if "CASA WONDERFUL" in c:
        return "CASA WONDERFUL"
    if "AUTOSERVICIO EL TIETAR" in c:
        return "AUTOSERVICIO EL TIETAR"
    if "TALLERES FONTARRON" in c:
        return "TALLERES FONTARRON"
    if "HM ES" in c or "H&M" in c:
        return "HM"
    if "NATURA" in c:
        return "NATURA"
    if "FNAC" in c:
        return "FNAC"
    if "FCIA LUISA MANGAS" in c:
        return "FARMACIA LUISA MANGAS BLANCO"
    if "CEDIPSA" in c:
        return "E.S. CEDIPSA"
    if "LEROY MERLIN" in c:
        return "LEROY MERLIN"
    if "CARNICERIA ALFONSO" in c:
        return "CARNICERIA ALFONSO"
    if "PARKING PLAZA DEL REY" in c:
        return "PARKING PLAZA DEL REY"
    if "H10 ATLANTIC SUNSET" in c or "ATLAN. SUNSET" in c:
        return "H10 ATLANTIC SUNSET"
    if "OROTEANDA" in c:
        return "CRED OROTEANDA"
    if "TENERIFE NORTE" in c:
        return "AEROPUERTO TENERIFE NORTE"
    if "CERVECERIA LA ESFERA" in c:
        return "CERVECERIA LA ESFERA"
    if "PANISEI" in c:
        return "PANISEI"
    if "BARCELO.COM" in c:
        return "BARCELO.COM"
    if "FITNESS SPO" in c or "FITNESS SPORT" in c:
        return "FITNESS SPORT"
    if "MMD" in c or "MOVILIDAD MMD" in c:
        return "MOVILIDAD MMD"
    if "BEST BISTRO" in c:
        return "BEST BISTRO 2"
    if "CASUALFOOD" in c:
        return "CASUALFOOD"
    if "FLASCHEL BLUMEN" in c:
        return "FLASCHEL BLUMEN-AM."
    if "UBER" in c:
        return "UBER"
    if "SAGE" in c:
        return "SAGE"
    if "BM MEHRINGDAMM" in c:
        return "BM MEHRINGDAMM"
    if "PLENERGY" in c:
        return "PLENERGY"
    if "BARBARA ANN" in c:
        return "BARBARA ANN"
    if "MONDO DISKO" in c:
        return "MONDO DISKO"
    if "BACO IN TH" in c or "BACO IN THE" in c:
        return "BACO IN THE NIGHT"
    if "SALA BACO" in c:
        return "SALA BACO"
    if "LIC 1480" in c:
        return "LIC 1480"
    if "CHIVACHIVITA" in c:
        return "CHIVACHIVITA"
    if "PO YO QUE SE" in c:
        return "PO YO QUE SE"
    if "CARLOS RAMOS" in c:
        return "CARLOS RAMOS"
    if "RESTAURANTE LA" in c:
        return "RESTAURANTE LA"
    if "TAXDOWN" in c:
        return "TAXDOWN"
    if "CERCE" in c:
        return "AYTO CERCEDILLA"
    if "SEITT R3 R5" in c:
        return "SEITT R3 R5"
    if "ODIN" in c:
        return "GRUPO ODIN SOLUCIONES INFORMATICAS"
    if "DEVOTO" in c:
        return "DEVOTO"
    if "MRSNACK" in c:
        return "MRSNACK HERRADO"
    if "PERRETXICO" in c:
        return "PERRETXICO"
    if "LIQUIDACION DEL CONTRATO" in c:
        return "LIQUIDACION CONTRATO"
    if "WALLAPOP" in c:
        return "WALLAPOP"
    if "AHORRO CONJUNTA" in c:
        return "AHORRO CONJUNTA"
    if "HOFMANN" in c:
        return "HOFMANN"
    if "ALLIANCE VENDIN" in c:
        return "ALLIANCE VENDIN"
    if "PIZZERIACARLOS" in c or "PIZZERIA CARLOS" in c:
        return "PIZZERIA CARLOS"
    if "BAR LA PISTA" in c:
        return "BAR LA PISTA"
    if "REY DE COPAS" in c:
        return "REY DE COPAS"
    if "XM MARKET" in c:
        return "XM MARKET"

    # Remove generic prefixes
    prefixes = [
        r"^PAGO EN ", r"^PAGO BIZUM EN ", r"^PAGO MOVIL EN ", 
        r"^COMPRA INTERNET EN ", r"^COMPRA BIZUM ", r"^COMPRA ",
        r"^RECIBO DE ", r"^RECIBO ", r"^DEVOLUCION TARJETA ",
        r"^TRANSFERENCIA INMEDIATA A FAVOR DE ", r"^TRANSFERENCIA INMEDIATA DE ",
        r"^TRANSFERENCIA EMITIDA A FAVOR DE ", r"^TRANSFERENCIA EMITIDA A ",
        r"^TRANSFERENCIA EMITIDA ", r"^TRANSFERENCIA RECIBIDA DE ",
        r"^TRANSFERENCIA A FAVOR DE ", r"^TRANSFERENCIA DE ",
        r"^TRASPASO RECIBIDO DE ", r"^TRASPASO EMITIDO A ",
        r"^BIZUM A FAVOR DE ", r"^BIZUM DE ", r"^BIZUM ENVIADO A ", r"^BIZUM RECIBIDO DE ",
        r"^RETIRADA DE EFECTIVO EN CAJERO AUTOMATICO ", r"^RETIRADA DE EFECTIVO EN CAJERO AUTO"
    ]
    for p in prefixes:
        c = re.sub(p, "", c)
        
    # Remove location suffixes
    suffixes = [
        r"\s+MADRID\s+ES$", r"\s+ES$", r"\s+MADRID$",
        r"\s+VALDEBERNARDO MADRID ES$", r"\s+VALDEBERNARDO I VICALVARO ES$",
        r"\s+SANTA EUGENIA MADRID ES$", r"\s+SANTA EUGENIA RONDA PORRIES$",
        r"\s+RONDA PORRIES$", r"\s+RIVAS-VACIAMADRSAN SEBASTIANES$",
        r"\s+RIVAS VACIAMAES$", r"\s+RIVAS RIVAS VACIAMAES$", r"\s+RIVAS RIVAS -VACIAMES$",
        r"\s+ARENYS DE MU ES$", r"\s+SOTILLOFUENTE DE LA ES$", r"\s+SOTILLO DE LAES$",
        r"\s+SOTILLO DE LA ES$", r"\s+SANTA MARIA DES$", r"\s+SANTA MARIA DE ES$",
        r"\s+GETAFE ES$", r"\s+SEVILLA ES$", r"\s+MORATALMADRID ES$", r"\s+BUSTARVIEJO ES$",
        r"\s+SANTO TOME DEES$", r"\s+EL MOLAR ES$", r"\s+ZEUS ES$", r"\s+ZARAGOZA ES$",
        r"\s+BARCELONA ES$", r"\s+CARABANCHEL ES$", r"\s+PUERTO DE SANES$",
        r"\s+LA LAGUNA ES$", r"\s+VALLECAS ES$", r"\s+PALMA DE MALL$",
        r"\s+SCHOENEFELD$", r"\s+BERLIN KREUZB$", r"\s+BERLIN$", r"\s+LUXEMBOURG LU$",
        r"\s+LUXEMBOURG$"
    ]
    for s in suffixes:
        c = re.sub(s, "", c)
        
    c = c.strip(",. ")

    # Clean up names in Bizum/Transfer concepts
    names = ["ROBERTO PINO JIMENEZ", "GLORIA PANERO DIAZ", "AGUSTIN HERNANDEZ GIL GONZALEZ", "AGUSTIN HERNANDEZ ALONSO",
             "HERNANDEZ-GIL ALONSO AGUSTIN", "ANA MARIA HERNANDEZ GIL ALONSO", "AGUSTIN HERNANDEZ-GIL", "EDUARDO GARCIA MUNOZ",
             "CARLA GONZALEZ JAEN", "LLUVIA MORA MUNOZ", "FRANCISCO DE BORJA TERREL LEON", "CESAR RODRIGUEZ MANZARBEITIA",
             "ALBERTO RUBIO GARCIA", "JOSE OCHOA GIL DE PAREJA", "VICTOR VILLANUEVA VALERO",
             "AARON IVAN REINA NOGUERALES", "NICO HERNANDEZ-GIL GONZALEZ", "RAUL ZURITA SANCHEZ", "MERCEDES RUIZ MENDEZ",
             "MARIA MATEOS", "LETICIA COLINAS CANO", "RODRIGO SANCHEZ ALONSO", "IRENE COUSO RODRIGUEZ", 
             "MARIA DEL CARMEN JAEN MAGAN", "NURIA GARRIDO ROMA", "ANA MARIA JAEN MAGAN", "JUAN JOSE GONZALEZ JAEN",
             "CLARA MENGIBAR ARAQUE", "DANIEL FERNANDEZ DEL CASTILLO HURTADO", "CARMEN MARIA GONZALEZ MANSO",
             "ALICIA BENITO ANDRES", "ROSA MARIA ORTEGA", "ROSA MARIA ORTEGA CUESTA", "MARIA JUAREZ TORRES",
             "CRISTINA GARCIA GARCIA", "MONICA SOLANO DE LAS HERAS", "CONCEPCION GONZALEZ FERNANDEZ",
             "GUSTAVO ALEJANDRO CASTANO GONZALEZ", "SINDY ALEJANDRA GOMEZ HENAO", "MIRIAM BLANCO BELTRAN",
             "LOURDES MARTIN FLOREZ", "MARIA GLORIA GONZALEZ PANERO", "SUSANA ORIVE MOLLEDA", "JUAN ENRIQUE BILBAO CEPERO",
             "AGUSTIN HERNANDEZ GIL", "AGUSTIN HERNANDEZ-GIL ALONSO", "AGUSTIN HERNANDEZ", "AGUSTIN HERNANDEZ ALONSO",
             "AGUSTIN HERNANDEZ GIL GONZALEZ", "AGUSTIN HERNANDEZ-GIL ALONSO", "AGUSTIN HERNANDEZ GIL",
             "AGUSTIN HERNANDEZ GIL GONZALEZ", "AGUSTIN HERNANDEZ-GIL ALONSO", "AGUSTIN", "CARLA"]
             
    for name in names:
        normalized_name = "".join(x for x in unicodedata.normalize('NFD', name.upper()) if unicodedata.category(x) != 'Mn')
        if normalized_name in c:
            orig_upper = text.upper()
            if "BIZUM" in orig_upper:
                return f"BIZUM {normalized_name}"
            elif "TRANSFERENCIA" in orig_upper:
                return f"TRANSFERENCIA {normalized_name}"
            elif "TRASPASO" in orig_upper:
                return f"TRASPASO {normalized_name}"
            else:
                return normalized_name

    # Specific cleanups if it doesn't match above name check but is a generic transfer
    if "TRANSFERENCIA EMITIDA" in c or c == "PERIODICA":
        return "TRANSFERENCIA PERIODICA"
        
    return c

def parse_date(date_str):
    if not date_str:
        return ""
    parts = date_str.strip().split('/')
    if len(parts) == 3:
        return f"{parts[2]}-{parts[1]}-{parts[0]}"
    return date_str

def parse_amount(amount_str):
    if not amount_str:
        return 0.0
    s = amount_str.strip().replace('€', '').replace(' ', '')
    if ',' in s:
        s = s.replace('.', '')
        s = s.replace(',', '.')
    return float(s)

def run_etl():
    all_rows = []
    
    # Process ING
    with open('ING_20260101_202060623.csv', mode='r', encoding='utf-8') as f:
        reader = csv.DictReader(f, delimiter=';')
        for row in reader:
            raw_date = row.get('F. VALOR', '').strip()
            date = parse_date(raw_date)
            desc = row.get('DESCRIPCIÓN', '').strip()
            com = row.get('COMENTARIO', '').strip()
            concept = clean_concept(desc, com)
            
            raw_amount = row.get('IMPORTE (€)', '').strip()
            amount = parse_amount(raw_amount)
            
            all_rows.append({
                'Fecha': date,
                'Cuenta': 'Conjunta',
                'Concepto_Limpio': concept,
                'Importe': amount
            })
            
    # Process Santander
    with open('SAN_20260101_20260623.csv', mode='r', encoding='utf-8') as f:
        reader = csv.DictReader(f, delimiter=';')
        for row in reader:
            fecha_valor = row.get('FECHA VALOR', '').strip()
            fecha_operacion = row.get('FECHA OPERACIÓN', '').strip()
            raw_date = fecha_valor if fecha_valor else fecha_operacion
            date = parse_date(raw_date)
            
            concept_raw = row.get('CONCEPTO', '').strip()
            concept = clean_concept(concept_raw)
            
            raw_amount = row.get('IMPORTE EUR', '').strip()
            amount = parse_amount(raw_amount)
            
            all_rows.append({
                'Fecha': date,
                'Cuenta': 'Personal',
                'Concepto_Limpio': concept,
                'Importe': amount
            })
            
    # Sort descending by Date
    all_rows.sort(key=lambda x: (x['Fecha'], x['Cuenta'], x['Concepto_Limpio']), reverse=True)
    
    # Write to movements file
    with open('movimientos_unificados.csv', mode='w', encoding='utf-8', newline='') as f:
        writer = csv.writer(f, delimiter=';')
        writer.writerow(['Fecha', 'Cuenta', 'Concepto_Limpio', 'Importe'])
        for r in all_rows:
            # Consistent amount formatting: dot decimal separator, 2 decimal places
            amt_str = f"{r['Importe']:.2f}"
            writer.writerow([r['Fecha'], r['Cuenta'], r['Concepto_Limpio'], amt_str])
            
    print("ETL execution completed successfully. File 'movimientos_unificados.csv' populated.")

if __name__ == '__main__':
    run_etl()
