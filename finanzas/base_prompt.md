# PROPÓSITO
Actúa como un script de ingeniería de datos (ETL). Tu único objetivo es fusionar, limpiar y normalizar los movimientos bancarios de dos archivos CSV independientes en un único archivo CSV estructurado y homogéneo.

# INFORMACIÓN DE ENTRADA Y MAPEO
Debes mapear las columnas de los archivos de entrada (que empiezan en la línea 1) a nuestro formato estándar de salida:

1. **Bloque de ING (Cuenta CONJUNTA):**
   - `F. VALOR` -> Mapear a columna `Fecha`.
   - `DESCRIPCIÓN` y `COMENTARIO` -> Combinar y limpiar en la columna `Concepto_Limpio`.
   - `IMPORTE (€)` -> Mapear a columna `Importe`.
   - Añadir valor fijo en cada fila: `Cuenta` = 'Conjunta'

2. **Bloque de Santander (Cuenta PERSONAL):**
   - `FECHA VALOR` -> Mapear a columna `Fecha` (si viniera vacía en alguna fila, usar `FECHA OPERACIÓN`).
   - `CONCEPTO` -> Limpiar en la columna `Concepto_Limpio`.
   - `IMPORTE EUR` -> Mapear a columna `Importe`.
   - Añadir valor fijo en cada fila: `Cuenta` = 'Personal'

# REGLAS DE NORMALIZACIÓN
1. **Formato de Fecha:** Transforma todas las fechas al formato estándar `AAAA-MM-DD`.
2. **Importes:** Asegúrate de que todos los importes sean numéricos con decimales separados por punto (`.`) o coma (`,`) de forma consistente. Los gastos deben ir en negativo y los ingresos en positivo. Quita el símbolo € o letras si las hubiera.
3. **Limpieza de Conceptos:** Simplifica el texto eliminando códigos de barras, identificadores de transferencia innecesariamente largos, fechas repetidas o cadenas de caracteres aleatorias. Deja solo el nombre del comercio o concepto legible (ej. "MERCADONA", "NOMINA", "IBERDROLA").

# ARCHIVOS DE ENTRADA

## BLOQUE 1: ING (Cuenta Conjunta)
F. VALOR;CATEGORÍA;SUBCATEGORÍA;DESCRIPCIÓN;COMENTARIO;IMPORTE (€);SALDO (€)
21/06/2026;Otros gastos;Gasto Bizum;Bizum enviado a ROBERTO PINO JIMENEZ Regalo marisol;;-15,00;309,31
21/06/2026;Otros gastos;Transferencias;Transferencia emitida a Nico Indexa Nico indexa cumple;;-250,00;324,31
20/06/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de GLORIA PANERO DIAZ Nico felicidades;;100,00;574,31
20/06/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA VALDEBERNARDO MADRID ES;;-33,38;474,31
20/06/2026;Compras;Compras (otros);Pago en TPV VALDEBERNARDO I VICALVARO ES;;-44,80;507,69
20/06/2026;Otros gastos;Transferencias;Transferencia emitida a Agustin Hernandez Gil Hotel;;-1.496,00;552,49
20/06/2026;Movimientos excluidos;Traspaso entre cuentas;Traspaso recibido de AGUSTIN Movimiento ING;;2.000,00;2.048,49
20/06/2026;Compras;Compras (otros);Pago en Temu.com;;-32,22;48,49
19/06/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en GINOS LA GAVIA MADRID ES;;-39,47;80,71
19/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* FW9BY6815;;-14,99;120,18
19/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* P96JU9AU5;;-5,99;135,17
18/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* NR8TW2VL4;;-5,96;141,16
17/06/2026;Alimentación;Supermercados y alimentación;Pago en COCOLISO MADRID ES;;-16,55;147,12
17/06/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-33,27;163,67
17/06/2026;Hogar;Luz y gas;Recibo COMERCIALIZADORA REGULADA, GAS   POWER,;;-81,28;196,94
15/06/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-26,75;278,22
14/06/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en EL GALLITO DEL CORRAL MADRID ES;;-3,30;304,97
13/06/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS RIVAS VACIAMAES;;-3,20;308,27
13/06/2026;Educación y salud;Deporte y gimnasio;Pago en DECATHLON RIVAS-VACIAMADRSAN SEBASTIANES;;-59,99;311,47
12/06/2026;Alimentación;Supermercados y alimentación;Pago en LA BOUTIQUE DE LA CARNE JMADRID ES;;-31,52;371,46
12/06/2026;Alimentación;Supermercados y alimentación;Pago en LA POLLERIA DE AZAHARA MADRID ES;;-19,95;402,98
12/06/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-35,36;422,93
12/06/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-32,10;458,29
12/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* NL0WR6MP4;;-22,90;490,39
10/06/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-40,73;513,29
09/06/2026;Hogar;Mantenimiento del hogar;Pago en SP NATULIM ARENYS DE MU ES;;-44,72;554,02
09/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* N38J88I74;;-5,79;598,74
08/06/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-7,07;604,53
08/06/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-62,44;611,60
08/06/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Glovo 05JUN M1LYNK83;;-41,31;674,04
07/06/2026;Alimentación;Supermercados y alimentación;Pago en ALIMENTACION Y BAZAR MADRID ES;;-16,40;715,35
07/06/2026;Alimentación;Supermercados y alimentación;Pago en COCOLISO MADRID ES;;-2,00;731,75
06/06/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de MARIA DEL CARMEN JAEN MAGAN Cumple de Nico;;30,00;733,75
06/06/2026;Otros gastos;Gasto Bizum;Bizum enviado a NURIA GARRIDO ROMA Regalo Thiago;;-10,00;703,75
06/06/2026;Educación y salud;Deporte y gimnasio;Pago en DECATHLON RIVAS-VACIAMADRSAN SEBASTIANES;;-302,90;713,75
06/06/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de RODRIGO SANCHEZ ALONSO Nico Muy Guapo;;64,00;1.016,65
06/06/2026;Compras;Ropa y complementos;Pago en M H OUTLET 2009 SL MADRID ES;;-64,85;952,65
06/06/2026;Otros gastos;Gasto Bizum;Bizum enviado a LETICIA COLINAS CANO Vips;;-25,00;1.017,50
06/06/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de IRENE COUSO RODRIGUEZ Emilio drinks;;3,75;1.042,50
04/06/2026;Compras;Compras (otros);Pago en WWW.AMAZON* N39A28OR4;;-33,99;1.038,75
04/06/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;1.072,74
03/06/2026;Otros gastos;Transferencias;Transferencia emitida a Zazuar scm Nico hernandez gil 1A;;-45,00;1.127,64
02/06/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario mayo 2026;;-150,00;1.172,64
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-9,14;1.322,64
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-8,13;1.331,78
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-9,33;1.339,91
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-10,06;1.349,24
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-10,00;1.359,30
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-3,70;1.369,30
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-8,70;1.373,00
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-8,76;1.381,70
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-8,30;1.390,46
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-10,88;1.398,76
02/06/2026;Compras;Compras (otros);Pago en Temu.com;;-84,54;1.409,64
02/06/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.494,18
01/06/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-111,23;1.569,18
01/06/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-271,57;1.680,41
01/06/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-308,90;1.951,98
01/06/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-165,00;2.260,88
31/05/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;1.000,00;2.425,88
31/05/2026;Otros gastos;Suscripciones;Pago en Disney Plus;;-15,99;1.425,88
29/05/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Gastos varios;;1.000,00;1.441,87
28/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE AGORA MADRID ES;;-29,80;441,87
27/05/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ANA MARIA JAEN MAGAN Regalo cumple nico;;100,00;471,67
26/05/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-26,36;371,67
25/05/2026;Hogar;Decoración y mobiliario;Pago en METODO CURLY NAVIA ES;;-63,60;398,03
24/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en GRUPO PLAZA 1 MADRID ES;;-11,30;461,63
23/05/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de LLUVIA MORA MUNOZ Cena;;37,00;472,93
23/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en BAR LA PISTA GETAFE ES;;-73,20;435,93
23/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en POKIDDO GETAFE ES;;-22,00;509,13
23/05/2026;Otros gastos;Gasto Bizum;Bizum enviado a Daniel Fernandez del Castillo Hurtado Coca colq;;-3,00;531,13
23/05/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-11,70;534,13
20/05/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-100,96;545,83
20/05/2026;Compras;Compras (otros);Pago en WWW.AMAZON* NA7OZ5H14;;-9,99;646,79
19/05/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-23,31;656,78
19/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE AGORA MADRID ES;;-20,30;680,09
19/05/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-3,86;700,39
17/05/2026;Alimentación;Supermercados y alimentación;Pago en PALACIO DEL POLLO MADRID ES;;-20,40;704,25
16/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en BAR ALCOEVA SANTA MARIA DES;;-47,70;724,65
16/05/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ANA MARIA JAEN MAGAN Bizum de Ana maria;;25,00;772,35
16/05/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en BAR LA RESERVA SOTILLO DE LAES;;-124,90;747,35
15/05/2026;Alimentación;Supermercados y alimentación;Pago en DIA RETAIL ESPA¥A SOTILLOFUENTE DE LA ES;;-48,25;872,25
12/05/2026;Compras;Belleza, peluquería y perfumería;Pago en HUGE BANG THERAPY MADRID ES;;-180,00;920,50
12/05/2026;Ocio y viajes;Libros, música y videojuegos;Pago en EDUCIONA BIAR ES;;-9,00;1.100,50
12/05/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-12,15;1.109,50
12/05/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-36,08;1.121,65
10/05/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Varios campamento;;500,00;1.157,73
10/05/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;500,00;657,73
10/05/2026;Otros gastos;Transferencias;Transferencia emitida a Colegio nueva castilla SL Campamento Nico Hernandez Gil Gonzalez;;-370,00;157,73
09/05/2026;Alimentación;Supermercados y alimentación;Pago en CARREF VALLECAS BAENA ES;;-47,17;527,73
09/05/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA GALERIA MORATALMADRID ES;;-35,60;574,90
09/05/2026;Alimentación;Supermercados y alimentación;Pago en LA BOUTIQUE DE LA CARNE JMADRID ES;;-15,75;610,50
09/05/2026;Alimentación;Supermercados y alimentación;Pago en LA POLLERIA DE AZAHARA MADRID ES;;-18,70;626,25
09/05/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-26,69;644,95
09/05/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-29,48;671,64
08/05/2026;Alimentación;Supermercados y alimentación;Pago en ALIMENTACION LIN MADRID ES;;-4,99;701,12
08/05/2026;Alimentación;Supermercados y alimentación;Pago en SP VITAMINA JOTA SL;;-117,00;706,11
05/05/2026;Compras;Compras (otros);Pago en WWW.AMAZON* N69O51454;;-6,95;823,11
05/05/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;830,06
04/05/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-71,58;884,96
04/05/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-308,90;956,54
04/05/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-236,01;1.265,44
04/05/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.501,45
04/05/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-165,00;1.576,45
03/05/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario abril 2026;;-150,00;1.741,45
02/05/2026;Otros gastos;Transferencias;Transferencia emitida a Agustin Hernandez Gil Movimiento ING;;-500,00;1.891,45
02/05/2026;Movimientos excluidos;Traspaso entre cuentas;Traspaso recibido de AGUSTIN Movimiento ING;;500,00;2.391,45
01/05/2026;Alimentación;Supermercados y alimentación;Pago en XM MARKET MADRID ES;;-8,80;1.891,45
01/05/2026;Alimentación;Supermercados y alimentación;Pago en ALDI SANTA EUGENIA RONDA PORRI¥AES;;-12,63;1.900,25
01/05/2026;Otros gastos;Suscripciones;Pago en Disney Plus;;-15,99;1.912,88
29/04/2026;Hogar;Luz y gas;Recibo COMERCIALIZADORA REGULADA, GAS   POWER,;;-156,32;1.928,87
29/04/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Gastos varios;;1.000,00;2.085,19
28/04/2026;Alimentación;Supermercados y alimentación;Pago en GRANOLETTA MADRID ES;;-63,60;1.085,19
28/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en CAFETERIA LOS PERALES MADRID ES;;-6,20;1.148,79
27/04/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-86,76;1.154,99
26/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en IGNACIO VIDAL MARTINEZ MONTES;;-58,50;1.241,75
26/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ANA MARIA JAEN MAGAN Bizum de Ana maria;;20,00;1.300,25
26/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de IRENE COUSO RODRIGUEZ Cegi;;7,00;1.280,25
25/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a CLARA MENGIBAR ARAQUE Loteria;;-6,00;1.273,25
25/04/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Feria carla;;50,00;1.279,25
25/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a LETICIA COLINAS CANO Feria carla;;-50,00;1.229,25
25/04/2026;Compras;Compras (otros);Devolución Tarjeta WWW.AMAZON* NB0IO3W24 LUXEMBOURG LU;;22,45;1.279,25
24/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en BRASIL SEVILLA ES;;-3,40;1.256,80
23/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;950,00;1.260,20
22/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a JUAN JOSE GONZALEZ JAEN Regalo yaya;;-24,00;310,20
21/04/2026;Movimientos excluidos;Traspaso entre cuentas;Traspaso emitido a CARLA Movimiento ING;;-307,89;334,20
21/04/2026;Movimientos excluidos;Traspaso entre cuentas;Traspaso recibido de CARLA Varios;;307,89;642,09
21/04/2026;Movimientos excluidos;Traspaso entre cuentas;Traspaso recibido de CARLA Varios;;307,89;334,20
21/04/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-19,84;26,31
21/04/2026;Alimentación;Supermercados y alimentación;Pago en LA BOUTIQUE DE LA CARNE JMADRID ES;;-10,25;46,15
21/04/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-26,77;56,40
21/04/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-26,24;83,17
21/04/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-32,47;109,41
21/04/2026;Compras;Compras (otros);Pago en WWW.AMAZON* NW6US0I04;;-23,98;141,88
20/04/2026;Alimentación;Supermercados y alimentación;Pago en CARNICAS ALONSO MADRID ES;;-6,00;165,86
18/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a NURIA GARRIDO ROMA Comida;;-43,00;171,86
18/04/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-36,03;214,86
18/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de MARIA MATEOS Desayuno;;10,00;250,89
18/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en GRUPO PLAZA 1 RONDA PORRI¥AES;;-30,20;240,89
18/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de NURIA GARRIDO ROMA desayuno tranquilo;;10,10;271,09
16/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE AGORA MADRID ES;;-8,50;260,99
15/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a CARMEN MARIA GONZALEZ MANSO Dados;;-7,00;269,49
14/04/2026;Compras;Belleza, peluquería y perfumería;Pago en HUGE BANG THERAPY MADRID ES;;-180,00;276,49
14/04/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA LA GAVIA MADRID ES;;-89,76;456,49
14/04/2026;Compras;Ropa y complementos;Pago en PRIMARK MADRID LA GA;;-50,90;546,25
13/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Glovo 10APR MRANEBYS;;-39,85;597,15
12/04/2026;Compras;Compras (otros);Pago en EL CORTE INGLES-DEPARTAM.MADRID ES;;-2,35;637,00
12/04/2026;Compras;Compras (otros);Pago en EL CORTE INGLES-DEPARTAM.MADRID ES;;-2,20;639,35
12/04/2026;Compras;Compras (otros);Pago en EL CORTE INGLES-DEPARTAM.MADRID ES;;-79,45;641,55
12/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;200,00;721,00
12/04/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Varios;;200,00;521,00
11/04/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-4,35;321,00
10/04/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ALICIA BENITO ANDRES comida;;21,00;325,35
10/04/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-39,62;304,35
09/04/2026;Compras;Compras (otros);Pago en WWW.AMAZON* NB0IO3W24;;-22,45;343,97
07/04/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-15,14;366,42
07/04/2026;Alimentación;Supermercados y alimentación;Pago en LA POLLERIA DE AZAHARA MADRID ES;;-10,97;381,56
07/04/2026;Alimentación;Supermercados y alimentación;Pago en LIZ ROCIO PEREIRA VERA MADRID ES;;-3,27;392,53
07/04/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-26,84;395,80
07/04/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-23,10;422,64
07/04/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;445,74
06/04/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-55,35;500,64
05/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Glovo 02APR MSCY1XXB;;-36,89;555,99
04/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en LA TABERNA DE BUSTAR BUSTARVIEJO ES;;-37,00;592,88
02/04/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en La Martinuca;;-405,00;629,88
02/04/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.034,88
01/04/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Bizum leti y mama;;168,00;1.109,88
01/04/2026;Otros gastos;Gasto Bizum;Bizum enviado a ANA MARIA JAEN MAGAN Feria;;-38,00;941,88
01/04/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario marzo 2026;;-200,00;979,88
01/04/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-362,64;1.179,88
01/04/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-334,90;1.542,52
01/04/2026;Otros gastos;Transferencias;Transferencia emitida a Rosa Maria Ortega Alquiler plaza garaje;;-165,00;1.877,42
31/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a LETICIA COLINAS CANO Sin concepto;;-130,00;2.042,42
31/03/2026;Otros gastos;Suscripciones;Pago en Disney Plus;;-15,99;2.172,42
30/03/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-80,32;2.188,41
30/03/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de NMD GRAN VIA S L U Pago - La Martinuca - Visit CEO;;405,00;2.268,73
30/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Glovo 27MAR MD5J4WH6;;-45,17;1.863,73
28/03/2026;Alimentación;Supermercados y alimentación;Pago en LA POLLERIA DE AZAHARA MADRID ES;;-23,00;1.908,90
28/03/2026;Alimentación;Supermercados y alimentación;Pago en LIZ ROCIO PEREIRA VERA MADRID ES;;-12,49;1.931,90
28/03/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-27,38;1.944,39
28/03/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-31,35;1.971,77
28/03/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Gastos varios;;1.000,00;2.003,12
26/03/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;1.000,00;1.003,12
24/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Madnum;;-13,80;3,12
23/03/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-53,10;16,92
22/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a MARIA JUAREZ TORRES Honest green;;-80,00;70,02
21/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a Rosa Maria Ortega Cuesta Fianza plaza garaje;;-165,00;150,02
21/03/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Fianza parking;;165,00;315,02
20/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a CARMEN MARIA GONZALEZ MANSO Narices de payaso;;-2,00;150,02
20/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en La Martinuca;;-22,90;152,02
19/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a JUAN JOSE GONZALEZ JAEN Regalo hele;;-60,00;174,92
18/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a ANA MARIA JAEN MAGAN Regalo mama y correos;;-34,00;234,92
18/03/2026;Compras;Ropa y complementos;Pago en SP DON DISFRAZ;;-61,96;268,92
17/03/2026;Alimentación;Supermercados y alimentación;Pago en LIZ ROCIO PEREIRA VERA MADRID ES;;-9,20;330,88
17/03/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-24,94;340,08
17/03/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-24,29;365,02
17/03/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-13,05;389,31
17/03/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-26,31;402,36
16/03/2026;Compras;Compras (otros);Pago en MCïDONALDS MADRID C.C. LES;;-6,77;428,67
16/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en 100 MONTADITOS LA GAVIA MADRID ES;;-17,20;435,44
16/03/2026;Compras;Ropa y complementos;Pago en TRAMAS LA GAVIA MADRID ES;;-15,99;452,64
15/03/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de Cristina Garcia Garcia Disfraz Neizan;;31,00;468,63
15/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE AGORA MADRID ES;;-41,80;437,63
15/03/2026;Alimentación;Supermercados y alimentación;Pago en PANADERIA JUAN SANZ SANTO TOME DEES;;-18,82;479,43
14/03/2026;Vehículo y transporte;Gasolina y combustible;Pago en E.S. EL MOLAR S.A. EL MOLAR ES;;-69,94;498,25
14/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE PLAZA MADRID ES;;-20,40;568,19
13/03/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-5,70;588,59
11/03/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-85,64;594,29
10/03/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-44,04;679,93
09/03/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-327,08;723,97
07/03/2026;Alimentación;Supermercados y alimentación;Pago en EXPPADRECLARET MADRID ES;;-4,11;1.051,05
07/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a MERCEDES RUIZ MENDEZ Comida;;-90,00;1.055,16
06/03/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Carla Gonzalez Jaen;;500,00;1.145,16
05/03/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de MARIA MATEOS Regalito Nuria;;9,00;645,16
05/03/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;636,16
04/03/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en LA ESPIGA ARTESANA ZEUS ES;;-3,20;691,06
03/03/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-59,07;694,26
03/03/2026;Otros gastos;Suscripciones;Pago en Disney Plus;;-15,99;753,33
02/03/2026;Compras;Compras (otros);Pago en CARRERA INFANTIL PAU DE VZARAGOZA ES;;-4,00;769,32
02/03/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-308,90;773,32
02/03/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.082,22
01/03/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario febrero 2026;;-150,00;1.157,22
01/03/2026;Otros gastos;Gasto Bizum;Bizum enviado a NURIA GARRIDO ROMA Vips;;-17,00;1.307,22
28/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en TRASGU MADRID ES;;-120,00;1.324,22
28/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;1.000,00;1.444,22
28/02/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-96,52;444,22
28/02/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-24,85;540,74
28/02/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-13,05;565,59
28/02/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-23,95;578,64
28/02/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Gastos varios;;500,00;602,59
27/02/2026;Otros gastos;Gasto Bizum;Bizum enviado a CLARA MENGIBAR ARAQUE Feliz dia de andalucia;;-23,00;102,59
27/02/2026;Otros gastos;Gasto Bizum;Bizum enviado a CLARA MENGIBAR ARAQUE Sin concepto;;-10,00;125,59
26/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de CARMEN MARIA GONZALEZ MANSO Firma libros;;9,00;135,59
26/02/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-3,10;126,59
26/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de MONICA SOLANO DE LAS HERAS Virus;;7,40;129,69
24/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;100,00;122,29
24/02/2026;Compras;Compras (otros);Pago en EL CORTE INGLES PARKING TOMAS LOPEZ ES;;-8,90;22,29
24/02/2026;Compras;Compras (otros);Pago en EL CORTE INGLES DEPARTAM.MADRID ES;;-18,99;31,19
23/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en La Martinuca;;-22,90;50,18
22/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en AMORDMADRE RONDA PORRIAES;;-104,00;73,08
21/02/2026;Otros gastos;Gasto Bizum;Bizum enviado a MARIA JUAREZ TORRES Labial;;-11,60;177,08
21/02/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA GALERIA MORATALMADRID ES;;-23,27;188,68
21/02/2026;Alimentación;Supermercados y alimentación;Pago en LOLI ENCURTIDOS MADRID ES;;-12,25;211,95
21/02/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-18,84;224,20
21/02/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-22,20;243,04
21/02/2026;Alimentación;Supermercados y alimentación;Pago en LA BOUTIQUE DE LA CARNE JMADRID ES;;-12,99;265,24
21/02/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-23,84;278,23
21/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de NURIA GARRIDO ROMA palomitas y mas;;20,00;302,07
20/02/2026;Ocio y viajes;Cine, teatro y espectáculos;Pago en CINESA LA GAVIA VALLECAS BARCELONA ES;;-27,60;282,07
20/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en PANOD MADRID ES;;-25,90;309,67
19/02/2026;Otros gastos;Transferencias;Transferencia emitida a Zazuar SCM Nico Hernandez Gil Gonzalez 1A Escuela de circo Carampa;;-23,00;335,57
18/02/2026;Compras;Belleza, peluquería y perfumería;Pago en HUGE BANG THERAPY MADRID ES;;-250,00;358,57
17/02/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-82,95;608,57
17/02/2026;Compras;Regalos y juguetes;Pago en CASA WONDERFUL MADRID ES;;-3,95;691,52
15/02/2026;Compras;Compras (otros);Pago Bizum en Ayto Madrid Deportes;;-3,00;695,47
15/02/2026;Compras;Compras (otros);Pago en AUTOSERVICIO EL TIETAR SANTA MARIA DES;;-3,25;698,47
14/02/2026;Alimentación;Supermercados y alimentación;Pago en LOLI ENCURTIDOS MADRID ES;;-8,00;701,72
14/02/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-27,78;709,72
14/02/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-31,97;737,50
14/02/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-9,40;769,47
13/02/2026;Otros gastos;Gasto Bizum;Bizum enviado a CARMEN MARIA GONZALEZ MANSO Cerve y pincho;;-6,50;778,87
13/02/2026;Compras;Compras (otros);Pago en TALLERES FONTARRON MADRID ES;;-278,19;785,37
12/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de CONCEPCION GONZALEZ FERNANDEZ VACACIONES VERANO;;750,00;1.063,56
11/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;250,00;313,56
11/02/2026;Compras;Ropa y complementos;Pago en HM ES0110;;-35,58;63,56
11/02/2026;Compras;Compras (otros);Pago en AMAZON* PX3QZ7FF5;;-21,99;99,14
11/02/2026;Hogar;Luz y gas;Recibo COMERCIALIZADORA REGULADA, GAS   POWER,;;-277,70;121,13
10/02/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-62,56;398,83
08/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de Ana Maria Hernandez Gil Alonso Regalos;;18,00;461,39
08/02/2026;Compras;Regalos y juguetes;Pago en NATURA LA GAVIA MADRID ES;;-6,90;443,39
08/02/2026;Compras;Electrónica;Pago en FNAC LA GAVIA VALLECAS REGENTA ES;;-33,15;450,29
08/02/2026;Alimentación;Supermercados y alimentación;Pago en CARREF VALLECAS BAENA ES;;-6,16;483,44
07/02/2026;Compras;Compras (otros);Pago en AMAZON* U45OL87R5;;-34,99;489,60
05/02/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-93,81;524,59
05/02/2026;Hogar;Mantenimiento del hogar;Pago en SP NATULIM;;-58,59;618,40
05/02/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;676,99
04/02/2026;Educación y salud;Farmacia, herbolario y nutrición;Pago en FCIA LUISA MANGAS BLANCO MADRID ES;;-27,57;731,89
04/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en RESTAURANTE PLAZA MADRID ES;;-2,20;759,46
03/02/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de LETICIA COLINAS CANO Granoletta;;26,80;761,66
03/02/2026;Alimentación;Supermercados y alimentación;Pago en GRANOLETTA MADRID ES;;-63,35;734,86
03/02/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en Glovo 31JAN MSFABFKX;;-82,18;798,21
02/02/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario enero 2026;;-150,00;880,39
02/02/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-243,71;1.030,39
02/02/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-308,90;1.274,10
02/02/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.583,00
01/02/2026;Educación y salud;Farmacia, herbolario y nutrición;Pago en FARMACIA MERCEDES MARTIN MADRID ES;;-5,44;1.658,00
31/01/2026;Vehículo y transporte;Gasolina y combustible;Pago en E.S. CEDIPSA CERRO I MADRID ES;;-62,05;1.663,44
31/01/2026;Alimentación;Supermercados y alimentación;Pago en LOLI ENCURTIDOS MADRID ES;;-7,10;1.725,49
31/01/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-18,37;1.732,59
31/01/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-21,00;1.750,96
31/01/2026;Alimentación;Supermercados y alimentación;Pago en LA BOUTIQUE DE LA CARNE JMADRID ES;;-15,44;1.771,96
31/01/2026;Alimentación;Supermercados y alimentación;Pago en FERCAMAR MADRID ES;;-20,59;1.787,40
31/01/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-27,98;1.807,99
31/01/2026;Otros gastos;Suscripciones;Pago en Disney Plus;;-15,99;1.835,97
29/01/2026;Compras;Ropa y complementos;Pago en HM ES0110;;-19,98;1.851,96
29/01/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Gastos varios;;500,00;1.871,94
28/01/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-67,78;1.371,94
28/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;1.000,00;1.439,72
27/01/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida Venta Wallapop S L;;160,00;439,72
26/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de GUSTAVO ALEJANDRO CASTANO GONZALEZ bolsa snow;;10,00;279,72
23/01/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Comida;;34,00;269,72
23/01/2026;Otros gastos;Gasto Bizum;Bizum enviado a CONCEPCION GONZALEZ FERNANDEZ Comida;;-34,00;235,72
22/01/2026;Alimentación;Supermercados y alimentación;Pago en AHORRAMAS MADRID ES;;-5,70;269,72
22/01/2026;Hogar;Mantenimiento del hogar;Pago en LEROY MERLIN RIVAS RIVAS -VACIAMES;;-8,18;275,42
22/01/2026;Otros gastos;Gasto Bizum;Bizum enviado a SINDY ALEJANDRA GOMEZ HENAO Vips;;-13,00;283,60
21/01/2026;Alimentación;Supermercados y alimentación;Pago en CARNICERIA ALFONSO MADRID ES;;-7,90;296,60
21/01/2026;Alimentación;Supermercados y alimentación;Pago en CHARCUTERIA EMILIO MADRID ES;;-25,00;304,50
21/01/2026;Alimentación;Supermercados y alimentación;Pago en POLLERIA D ESCUDERO MADRID ES;;-13,31;329,50
21/01/2026;Alimentación;Supermercados y alimentación;Pago en FRUTAS Y VERDURAS DIEGO MADRID ES;;-22,15;342,81
21/01/2026;Alimentación;Supermercados y alimentación;Pago en MERCADONA SANTA EUGENIA MADRID ES;;-77,25;364,96
21/01/2026;Compras;Compras (otros);Pago Bizum en Ayto Madrid Deportes;;-0,90;442,21
20/01/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en La Martinuca Barquill;;-16,50;443,11
19/01/2026;Compras;Compras (otros);Pago Bizum en Ayto Madrid Deportes;;-0,90;459,61
18/01/2026;Educación y salud;Deporte y gimnasio;Pago en DECATHLON RIVAS RIVAS VACIAMAES;;-17,99;460,51
18/01/2026;Otros gastos;Gasto Bizum;Bizum enviado a AGUSTIN HERNANDEZ-GIL ALONSO Jamon;;-107,00;478,50
17/01/2026;Vehículo y transporte;Parking y garaje;Pago en PARKING PLAZA DEL REY MADRID ES;;-14,65;585,50
17/01/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en PANOD VILLA DE PARIES;;-15,30;600,15
13/01/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida Venta Wallapop S L;;55,00;615,45
12/01/2026;Compras;Compras (otros);Pago Bizum en Ayto Madrid Deportes;;-3,00;560,45
11/01/2026;Ocio y viajes;Billetes de viaje;Devolución Tarjeta T2 AERP.TENERIFE NORTE.T2AEROPUERTO DEES;;30,00;563,45
11/01/2026;Ocio y viajes;Hotel y alojamiento;Pago en H10 ATLANTIC SUNSET SANT FRANCES ES;;-29,60;533,45
10/01/2026;Ocio y viajes;Hotel y alojamiento;Pago en Frot H10 Atlan. Sunset;;-1.128,78;563,05
09/01/2026;Vehículo y transporte;Gasolina y combustible;Pago en CRED OROTEANDA GRANADILLA ES;;-35,90;1.691,83
07/01/2026;Ocio y viajes;Hotel y alojamiento;Pago en H10 ATLANTIC SUNSET SANT FRANCES ES;;-3,00;1.727,73
07/01/2026;Ocio y viajes;Hotel y alojamiento;Pago en H10 ATLANTIC SUNSET SANT FRANCES ES;;-41,70;1.730,73
07/01/2026;Otros ingresos;Ingresos de otras entidades;Transferencia recibida de CARLA GONZALEZ JAEN Vacaciones;;700,00;1.772,43
07/01/2026;Ocio y viajes;Billetes de viaje;Pago en T2 AERP.TENERIFE NORTE.T2AEROPUERTO DEES;;-188,34;1.072,43
07/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de AGUSTIN HERNANDEZ-GIL ALONSO gastos;;1.000,00;1.260,77
07/01/2026;Hogar;Luz y gas;Recibo Naturgy Clientes, S.A.U.;;-28,93;260,77
06/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ANA MARIA JAEN MAGAN Loteria;;10,00;289,70
06/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de JUAN JOSE GONZALEZ JAEN Sin concepto;;10,00;279,70
06/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de ANA MARIA JAEN MAGAN Bizum de Ana maria;;50,00;269,70
05/01/2026;Ocio y viajes;Cafeterías y restaurantes;Pago en CERVECERIA LA ESFERA MADRID ES;;-109,10;219,70
05/01/2026;Alimentación;Supermercados y alimentación;Pago en PANISEI MADRID ES;;-9,00;328,80
05/01/2026;Hogar;Teléfono, TV e internet;Recibo Pepe Mobile, S.L.U.;;-54,90;337,80
04/01/2026;Alimentación;Supermercados y alimentación;Pago en COCOLISO MADRID ES;;-6,50;392,70
03/01/2026;Otros gastos;Transferencias;Transferencia emitida a CARLA GONZALEZ JAEN Regalo Nico mama y David;;-100,00;399,20
03/01/2026;Otros gastos;Transferencias;Transferencia emitida a Liliana Bostan Salario diciembre 2025;;-190,00;499,20
02/01/2026;Otros ingresos;Ingreso Bizum;Bizum recibido de MIRIAM BLANCO BELTRAN Regalo Hector;;9,00;689,20
02/01/2026;Otros gastos;Otros gastos (otros);Recibo zazuar scm;;-334,90;680,20
02/01/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-31,92;1.015,10
02/01/2026;Otros gastos;Otros gastos (otros);Recibo C.P POZA DE LA SAL 4-6;;-175,79;1.047,02
02/01/2026;Otros gastos;Transferencias;Transferencia emitida periódica;;-75,00;1.222,81
01/01/2026;Otros gastos;Gasto Bizum;Bizum enviado a AGUSTIN HERNANDEZ-GIL ALONSO Compra;;-65,00;1.297,81

## BLOQUE 2: Santander (Cuenta Personal)
FECHA OPERACIÓN;FECHA VALOR;CONCEPTO;IMPORTE EUR;SALDO
23/06/2026;22/06/2026;Bizum De Agustin Hernandez Gil Gonzalez Concepto Farmacia;28,00;3.787,48
23/06/2026;23/06/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjhvsw Ref. Mandato 5sa22257knsm4, De;-19,98;3.767,50
23/06/2026;23/06/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjhvsx Ref. Mandato 5sa22257knsm4, De;-39,00;3.728,50
22/06/2026;20/06/2026;Transferencia Inmediata De Agustin Hernandez Alonso, Concepto Hotel;1.496,00;3.788,23
22/06/2026;22/06/2026;Pago Movil En Farmacia Centra, Madrid Es, Tarj. :*398205;-28,75;3.759,48
19/06/2026;17/06/2026;Compra Barcelo.com, Palma De Mall, Tarjeta 5163830300398205 , Comision 0,00;-1.496,61;2.292,23
17/06/2026;17/06/2026;Transferencia Inmediata De Hernandez-gil Alonso Agustin, Concepto Pru;1,00;3.813,33
17/06/2026;15/06/2026;Compra Www.amazon* Nr3aq9vp4, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-24,49;3.788,84
15/06/2026;14/06/2026;Bizum De Ana Maria Hernandez Gil Alonso Concepto Regalo Nico;60,00;3.812,33
12/06/2026;12/06/2026;Pago Movil En Charcuteria Emi, Madrid Es, Tarj. :*398205;-29,00;3.752,33
09/06/2026;09/06/2026;Transferencia Inmediata A Favor De Ahorro Conjunta Concepto Ahorro Conjunta;-500,00;3.781,33
08/06/2026;07/06/2026;Compra Internet En Fsc Fitness Spo, Madrid Es, Tarj. :*398205;-49,90;4.344,03
08/06/2026;07/06/2026;Compra Bizum Ayto Madrid Pago Internet 07/06/2026;-61,95;4.282,08
08/06/2026;06/06/2026;Compra Movilidad Mmd, Madrid, Tarjeta 5163830300398205 , Comision 0,00;-0,75;4.281,33
04/06/2026;03/06/2026;Transferencia Inmediata A Favor De Agustin Hernandez-gil;-15.000,00;4.393,93
02/06/2026;31/05/2026;Liquidacion Periodica Prestamo 0049 5770 103 0049166;-473,53;19.476,53
02/06/2026;31/05/2026;Compra Best Bistro 2, Berlin, Tarjeta 5163830300398205 , Comision 0,00;-53,80;19.422,73
02/06/2026;31/05/2026;Compra Casualfood 3506 2, Schoenefeld, Tarjeta 5163830300398205 , Comision 0,00;-28,80;19.393,93
01/06/2026;31/05/2026;Bizum A Favor De Eduardo Garcia Munoz Concepto: Berlin;-39,50;21.689,36
01/06/2026;31/05/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-1.000,00;20.689,36
01/06/2026;01/06/2026;Compra Bizum Iberia 01/06/2026;-569,86;20.119,50
01/06/2026;29/05/2026;Compra Flaschel Blumen-am., Berlin, Tarjeta 5163830300398205 , Comision 0,00;-24,60;20.094,90
01/06/2026;29/05/2026;Compra Flaschel Blumen-am., Berlin, Tarjeta 5163830300398205 , Comision 0,00;-23,60;20.071,30
01/06/2026;29/05/2026;Compra Uber *trip, Help.uber.com, Tarjeta 5163830300398205 , Comision 0,00;-15,94;20.055,36
01/06/2026;30/05/2026;Compra Sage, Berlin Kreuzb, Tarjeta 5163830300398205 , Comision 0,00;-34,00;20.021,36
01/06/2026;29/05/2026;Compra Bm Mehringdamm Gmbh, Berlin, Tarjeta 5163830300398205 , Comision 0,00;-71,30;19.950,06
29/05/2026;29/05/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 04/2026-04/2026 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-87,74;21.731,73
29/05/2026;29/05/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 02/2026-02/2026 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-2,87;21.728,86
28/05/2026;28/05/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjgwpn Ref. Mandato 5sa22257knsm4, De;-7,20;22.119,47
28/05/2026;28/05/2026;Retirada De Efectivo En Cajero Automatico 004961210000 El 28/05/2026 A Las 19:58..pan:5163830300398205.;-300,00;21.819,47
27/05/2026;27/05/2026;Transferencia Inmediata De Hernandez-gil Alonso Agustin, Concepto Prueba;1,00;22.126,67
26/05/2026;26/05/2026;Pago Movil En Plenergy Us358, Vallecas Es, Tarj. :*398205;-51,17;22.125,67
25/05/2026;23/05/2026;Bizum De Lluvia Mora Munoz Concepto Helados;7,50;22.285,84
25/05/2026;24/05/2026;Bizum A Favor De Ana Maria Hernandez Gil Alonso Concepto: Caldo De Fisio;-104,00;22.181,84
25/05/2026;22/05/2026;Compra Uber *trip, Help.uber.com, Tarjeta 5163830300398205 , Comision 0,00;-5,00;22.176,84
22/05/2026;22/05/2026;Pago Movil En Barbara Ann, Madrid Es, Tarj. :*398205;-46,00;19.300,35
22/05/2026;22/05/2026;Pago Movil En Mondo Disko, Madrid Es, Tarj. :*398205;-27,00;19.273,35
22/05/2026;22/05/2026;Pago Movil En Sala Baco In Th, Madrid Es, Tarj. :*398205;-26,00;19.247,35
22/05/2026;22/05/2026;Pago Movil En Baco In The Nig, Madrid Es, Tarj. :*398205;-13,00;19.234,35
22/05/2026;22/05/2026;Pago Movil En Lic 1480, Madrid Es, Tarj. :*398205;-24,00;19.210,35
22/05/2026;25/05/2026;Nomina Mes;3.067,99;22.278,34
21/05/2026;19/05/2026;Compra Sp Indexa Capital Shop, Madrid, Tarjeta 5163830300398205 , Comision 0,00;-8,80;19.346,35
12/05/2026;12/05/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjgktj Ref. Mandato 5sa22257knsm4, De;-64,99;19.355,15
11/05/2026;10/05/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-500,00;19.420,14
07/05/2026;07/05/2026;Compra Internet En Fsc Fitness Spo, Madrid Es, Tarj. :*398205;-49,90;19.982,49
07/05/2026;05/05/2026;Compra Www.amazon* N61w89814, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-62,35;19.920,14
06/05/2026;06/05/2026;Recibo Indexa Mas Rentabilidad Acciones F.p. Nº Recibo 0049 6121 755 Bbjggst Ref. Mandato 50889768z-37986476, De;-500,00;20.039,69
06/05/2026;06/05/2026;Pago Movil En Mercadona Santa, Madrid Es, Tarj. :*398205;-7,30;20.032,39
04/05/2026;01/05/2026;Bizum A Favor De Francisco De Borja Terrel Leon Concepto: Agus Cumple Luana;-28,00;20.086,46
04/05/2026;02/05/2026;Transferencia Inmediata De Agustin Hernandez Alonso, Concepto Movimiento Ing;500,00;20.586,46
04/05/2026;30/04/2026;Compra Glovo 30apr Mjr2lcgs, Barcelona, Tarjeta 5163830300398205 , Comision 0,00;-46,77;20.539,69
30/04/2026;30/04/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 03/2026-03/2026 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-87,74;20.587,99
30/04/2026;30/04/2026;Liquidacion Periodica Prestamo 0049 5770 103 0049166;-473,53;20.114,46
28/04/2026;28/04/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjfrlt Ref. Mandato 5sa22257knsm4, De;-15,95;20.675,73
27/04/2026;25/04/2026;Pago Movil En Chivachivita Sl, Madrid Es, Tarj. :*398205;-23,89;21.208,18
27/04/2026;25/04/2026;Pago Movil En Po Yo Que Se, Madrid Es, Tarj. :*398205;-16,50;21.191,68
27/04/2026;26/04/2026;Transferencia Inmediata A Favor De Ahorro Conjunta Concepto Ahorro Conjunta;-500,00;20.691,68
24/04/2026;23/04/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-950,00;21.232,07
23/04/2026;24/04/2026;Nomina Mes;3.239,85;22.182,07
21/04/2026;20/04/2026;Compra Bizum Hofmann S L 20/04/2026;-16,68;18.975,34
21/04/2026;21/04/2026;Pago Movil En Mercadona Galer, Madrid Es, Tarj. :*398205;-33,12;18.942,22
17/04/2026;16/04/2026;Bizum A Favor De Aaron Ivan Reina Noguerales Concepto: Uber;-7,00;18.992,02
16/04/2026;15/04/2026;Pago Movil En Restaurante Ago, Madrid Es, Tarj. :*398205;-82,00;18.934,72
16/04/2026;15/04/2026;Bizum De Cesar Rodriguez Manzarbeitia Concepto Aupa Atleti;17,00;18.951,72
16/04/2026;15/04/2026;Bizum De Alberto Rubio Garcia Concepto Carapinga;17,00;18.968,72
16/04/2026;15/04/2026;Bizum De Jose Ochoa Gil De Pareja Concepto Fitbol;16,50;18.985,22
16/04/2026;15/04/2026;Bizum De Victor Villanueva Valero Concepto Champions;16,50;19.001,72
16/04/2026;16/04/2026;Pago Movil En Renfe Cercanias, Madrid Es, Tarj. :*398205;-2,70;18.999,02
15/04/2026;14/04/2026;Bizum A Favor De Cesar Rodriguez Manzarbeitia Concepto: Hala Madrid;-17,00;19.016,72
14/04/2026;14/04/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjfjgm Ref. Mandato 5sa22257knsm4, De;-55,35;19.033,72
13/04/2026;11/04/2026;Bizum De Agustin Hernandez Gil Gonzalez Concepto Camiseta;28,00;19.341,46
13/04/2026;12/04/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-200,00;19.141,46
13/04/2026;12/04/2026;Pago Movil En E.s. Cedipsa Ce, Madrid Es, Tarj. :*398205;-52,39;19.089,07
10/04/2026;09/04/2026;Transferencia Inmediata A Favor De Nico Hernandez-gil Gonzalez Concepto Inversion Nico;-1.000,00;19.313,46
08/04/2026;08/04/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjffbc Ref. Mandato 5sa22257knsm4, De;-33,85;20.313,46
07/04/2026;07/04/2026;Compra Internet En Fsc Fitness Spo, Madrid Es, Tarj. :*398205;-49,90;20.366,46
07/04/2026;07/04/2026;Pago Movil En Renfe Cercanias, Madrid Es, Tarj. :*398205;-3,40;20.363,06
07/04/2026;07/04/2026;Pago Movil En Alliance Vendin, Barcelona Es, Tarj. :*398205;-0,95;20.362,11
07/04/2026;07/04/2026;Pago Movil En Cerveceria Cruz, Madrid Es, Tarj. :*398205;-14,80;20.347,31
06/04/2026;03/04/2026;Transferencia Inmediata A Favor De Agustín Hernandez-gil Concepto Gastos Sanle;-100,00;20.366,36
06/04/2026;03/04/2026;Bizum De Ana Maria Hernandez Gil Alonso Concepto Casa Sanle;50,00;20.416,36
31/03/2026;31/03/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 02/2026-02/2026 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-84,87;20.939,89
31/03/2026;31/03/2026;Liquidacion Periodica Prestamo 0049 5770 103 0049166;-473,53;20.466,36
30/03/2026;29/03/2026;Transferencia Inmediata A Favor De Ahorro Conjunta Concepto Ahorro Conjunta Marzo;-500,00;21.274,76
30/03/2026;29/03/2026;Transferencia Inmediata A Favor De Agustin;-250,00;21.024,76
26/03/2026;26/03/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-1.000,00;21.774,76
24/03/2026;25/03/2026;Nomina Mes;3.203,58;22.774,76
23/03/2026;21/03/2026;Pago Movil En Grupo Sup Ahorr, Madrid Es, Tarj. :*398205;-29,28;19.634,69
23/03/2026;21/03/2026;Compra Bizum Pizzeriacarlosvalleca1 21/03/2026;-56,96;19.577,73
23/03/2026;21/03/2026;Compra Movilidad Mmd, Madrid, Tarjeta 5163830300398205 , Comision 0,00;-2,07;19.575,66
23/03/2026;21/03/2026;Compra Movilidad Mmd, Madrid, Tarjeta 5163830300398205 , Comision 0,00;-4,48;19.571,18
19/03/2026;17/03/2026;Compra Www.amazon*yp1kt6fh5, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-12,99;19.663,97
18/03/2026;18/03/2026;Pago Movil En Carlos Ramos Cl, Carabanchel Es, Tarj. :*398205;-150,00;19.676,96
16/03/2026;15/03/2026;Pago Movil En Restaurante La, Madrid Es, Tarj. :*398205;-20,70;19.844,96
16/03/2026;12/03/2026;Compra Taxdown, Madrid, Tarjeta 5163830300398205 , Comision 0,00;-18,00;19.826,96
12/03/2026;11/03/2026;Bizum A Favor De Cesar Rodriguez Manzarbeitia Concepto: Hala Madrid;-18,00;19.865,66
10/03/2026;10/03/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjdbtp Ref. Mandato 5sa22257knsm4, De;-107,00;19.883,66
09/03/2026;06/03/2026;Transferencia Inmediata A Favor De Ahorro Conjunta Concepto Ahorro Conjunta;-500,00;20.118,53
09/03/2026;07/03/2026;Compra Internet En Fsc Fitness Spo, Valle Del Oroes, Tarj. :*398205;-49,90;20.068,63
09/03/2026;07/03/2026;Compra Internet En Ayto De Cercedi, Cercedilla Es, Tarj. :*398205;-40,00;20.028,63
09/03/2026;09/03/2026;Bizum A Favor De Raul Zurita Sanchez Concepto: Cami Mesetarians;-12,00;20.016,63
09/03/2026;07/03/2026;Compra Www.amazon*w20rx6555, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-25,97;19.990,66
03/03/2026;01/03/2026;Compra Www.amazon*uj1j72dm5, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-18,90;20.618,53
02/03/2026;28/02/2026;Pago Movil En Rey De Copas, Madrid Es, Tarj. :*398205;-16,00;22.403,90
02/03/2026;28/02/2026;Liquidacion Periodica Prestamo 0049 5770 103 0049166;-473,53;21.930,37
02/03/2026;28/02/2026;Bizum De Victor Villanueva Valero Concepto Sin Concepto;20,00;21.950,37
02/03/2026;28/02/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-1.000,00;20.950,37
02/03/2026;01/03/2026;Transferencia Inmediata A Favor De Agustin Hernandez-gil Concepto Gastos;-300,00;20.650,37
02/03/2026;28/02/2026;Compra Uber *trip, Help.uber.com, Tarjeta 5163830300398205 , Comision 0,00;-12,94;20.637,43
27/02/2026;27/02/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 01/2026-01/2026 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-84,87;23.048,85
27/02/2026;27/02/2026;Recibo Qualitas Auto Classic, Concepto: Qualitas Auto Classic 8265kgg Aecs Trie Fr190 (so Incl.) Tot: 626,10 Cobertura: 27/02/2026-27/02/2027;-626,10;22.422,75
27/02/2026;27/02/2026;Pago Movil En Seitt R3 R5, Concejal Alejes, Tarj. :*398205;-0,95;22.421,80
27/02/2026;27/02/2026;Pago Movil En Seitt R3 R5, Concejal Alejes, Tarj. :*398205;-0,95;22.420,85
27/02/2026;27/02/2026;Pago Movil En Seitt R3 R5, Concejal Alejes, Tarj. :*398205;-0,95;22.419,90
25/02/2026;24/02/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-100,00;23.132,72
25/02/2026;25/02/2026;Transferencia Inmediata De Hernandez-gil Alonso Agustin, Concepto Pru;1,00;23.133,72
24/02/2026;25/02/2026;Nomina Mes;3.111,98;23.249,62
24/02/2026;23/02/2026;Compra Www.amazon* I561k0et5, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-16,90;23.232,72
23/02/2026;20/02/2026;Compra Www.amazon*op8o42sq5, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-10,54;20.137,64
19/02/2026;18/02/2026;Transferencia Inmediata A Favor De Grupo Odin Soluciones Informaticas, S.l. Concepto S40188;-2.001,95;20.148,18
17/02/2026;17/02/2026;Amortizacion Anticipada Prestamo 0049 5770 103 0049166;-4.000,00;22.150,13
16/02/2026;14/02/2026;Pago Movil En E.s. Moratalaz, Madrid Es, Tarj. :*398205;-53,67;26.202,99
16/02/2026;16/02/2026;Pago Movil En Renfe Cercanias, Madrid Es, Tarj. :*398205;-3,40;26.199,59
16/02/2026;16/02/2026;Pago Movil En Devoto 2618, Madrid Es, Tarj. :*398205;-14,90;26.184,69
16/02/2026;13/02/2026;Compra Glovo 13feb Mxxe12sz, Barcelona, Tarjeta 5163830300398205 , Comision 0,00;-34,56;26.150,13
13/02/2026;13/02/2026;Abono A S-f;9.298,36;26.256,66
11/02/2026;11/02/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-250,00;16.958,30
10/02/2026;10/02/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbjbywk Ref. Mandato 5sa22257knsm4, De;-7,99;17.208,30
09/02/2026;07/02/2026;Compra Internet En Fsc Fitness Spo, Valle Del Oroes, Tarj. :*398205;-49,90;17.216,29
03/02/2026;01/02/2026;Compra Uber *trip, Help.uber.com, Tarjeta 5163830300398205 , Comision 0,00;-14,96;17.266,19
02/02/2026;31/01/2026;Liquidacion Periodica Prestamo 0049 5770 103 0049166;-473,53;17.281,15
30/01/2026;30/01/2026;Recibo Tgss. Cotizacion 138 Reg.gral. (sist.esp, Concepto: Periodo Liquidacion: 12/2025-12/2025 Trabajador: Nif: X9117163d Idss: 07281249239694 Bostan --- Liliana;-84,57;17.879,68
30/01/2026;30/01/2026;Recibo Indexa Mas Rentabilidad Acciones F.p. Nº Recibo 0049 6121 755 Bbjblks Ref. Mandato 50889768z-37772578, De;-125,00;17.754,68
28/01/2026;28/01/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-1.000,00;17.964,25
22/01/2026;23/01/2026;Nomina Mes;3.310,39;18.964,25
21/01/2026;19/01/2026;Compra Amazon* 0h5cy8xy5, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-34,98;15.653,86
19/01/2026;17/01/2026;Bizum A Favor De Cesar Rodriguez Manzarbeitia Concepto: Berlin;-239,00;15.612,89
19/01/2026;17/01/2026;Pago Movil En Perretxico Chue, Madrid Es, Tarj. :*398205;-31,05;15.581,84
19/01/2026;18/01/2026;Bizum De Carla Gonzalez Jaen Concepto Jamon;107,00;15.688,84
16/01/2026;16/01/2026;Pago Movil En Restaurante La, Madrid Es, Tarj. :*398205;-87,35;15.851,89
15/01/2026;15/01/2026;Recibo Paypal Europe S.a.r.l. Et Cie S.c.a Nº Recibo 0049 6121 755 Bbhzzfg Ref. Mandato 5sa22257knsm4, De;-107,00;15.939,24
14/01/2026;14/01/2026;Bizum De Maria Gloria Gonzalez Panero Concepto Tabaco Gracias;58,00;16.046,24
12/01/2026;10/01/2026;Pago Movil En Restaurante Pan, Puerto De Sanes, Tarj. :*398205;-227,70;16.488,24
12/01/2026;12/01/2026;Transferencia Inmediata A Favor De Ahorro Conjunta Concepto Ahorro Conjunta;-500,00;15.988,24
09/01/2026;09/01/2026;Pago Movil En Mrsnack Herrado, La Laguna Es, Tarj. :*398205;-58,20;16.758,27
09/01/2026;07/01/2026;Compra Amazon* Zc91i4124, Luxembourg, Tarjeta 5163830300398205 , Comision 0,00;-42,33;16.715,94
07/01/2026;06/01/2026;Bizum A Favor De Juan Enrique Bilbao Cepero Concepto: Vino;-70,00;17.840,90
07/01/2026;06/01/2026;Bizum De Lourdes Martin Florez Concepto Caja De Vino;35,00;17.875,90
07/01/2026;07/01/2026;Compra Internet En Fsc Fitness Spo, Valle Del Oroes, Tarj. :*398205;-49,90;17.826,00
07/01/2026;07/01/2026;Bizum A Favor De Carla Gonzalez Jaen Concepto: Gastos;-1.000,00;16.826,00
07/01/2026;05/01/2026;Compra Uber *trip, Help.uber.com, Tarjeta 5163830300398205 , Comision 0,00;-9,53;16.816,47
05/01/2026;01/01/2026;Liquidacion Del Contrato 0001866 300;228,25;18.774,86
05/01/2026;04/01/2026;Transferencia Inmediata A Favor De Agustín Hernández-gil Alonso;-5.000,00;13.774,86
05/01/2026;04/01/2026;Transferencia Inmediata De Agustin Hernandez-gil Alonso, Concepto Transferencia Desde Myinvestor;1.000,00;14.774,86
05/01/2026;04/01/2026;Transferencia Inmediata A Favor De Agustin Hernandez-gil Alonso Concepto Inversion Extra;-500,00;14.274,86
05/01/2026;05/01/2026;Bizum De Susana Orive Molleda Concepto Taxi;9,00;14.283,86
05/01/2026;05/01/2026;Recibo Caja De Seguros Reunidos, S.a. Caser Nº Recibo 0049 6121 755 Bbhzrwj Ref. Mandato 34abs0001221, De;-76,68;14.207,18
05/01/2026;05/01/2026;Recibo Caja De Seguros Reunidos, S.a. Caser Nº Recibo 0049 6121 755 Bbhzrwz Ref. Mandato G00128733717, De;-296,28;13.910,90
05/01/2026;05/01/2026;Transferencia De Agustin Hernandez-gil Alonso, Concepto Transferencia Desde Myinvestor.;4.000,00;17.910,90
02/01/2026;01/01/2026;Bizum De Agustin Hernandez Gil Gonzalez Concepto Cumple Reyes Mesa;142,49;18.481,61
02/01/2026;01/01/2026;Bizum De Carla Gonzalez Jaen Concepto Compra;65,00;18.546,61

# FORMATO DE SALIDA REQUERIDO
Devuelve el resultado estrictamente en formato CSV válido, utilizando el punto y coma (`;`) como delimitador. 
No incluyas introducciones, ni explicaciones, ni bloques de texto antes o después del código. Solo el bloque de código con el CSV plano.

Las columnas exactas del CSV resultante deben ser:
Fecha;Cuenta;Concepto_Limpio;Importe
