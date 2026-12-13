# Ficha de propuesta — Evaluación Final Transversal

**Integrantes:** _Cristobal Navarro_ y _Matias Jimenez_

**Variante sorteada:** Regla R___ │ Interfaz I___  _(completar cuando el docente la asigne; la app ya implementa I1–I4)_

## Negocio
**Taller Mecánico Ruta 68** es un taller que hoy anota en cuaderno los trabajos de cada vehículo, lo que genera cobros
distintos para un mismo servicio, órdenes duplicadas y pérdida del seguimiento. Necesita una aplicación de escritorio
para registrar las órdenes de servicio, conocer en qué estado va cada trabajo y calcular su costo estimado, sin
depender de planillas ni papeles.

## Elemento principal y tipos (C1)
**Orden de servicio**, con datos comunes: código, cliente, vehículo (patente, marca, modelo, año entre 1980 y el año actual),
kilometraje (0 a 999.999), fecha de ingreso (no futura) y estado.

| Tipo | Dato propio 1 | Dato propio 2 |
|---|---|---|
| Mantención preventiva | Tipo de aceite: mineral, semisintético o sintético | Cantidad de filtros: 1 a 4 |
| Reparación mecánica | Horas de trabajo: 1 a 40 | Sistema afectado: motor, frenos, suspensión o transmisión |
| Revisión eléctrica | Puntos de revisión: 1 a 20 | Nivel de complejidad: básico, intermedio o avanzado |

## Valor calculado y regla de cada tipo (C2) — costo estimado
- **Mantención:** $35.000 + $6.000 por filtro + recargo de aceite (mineral $0, semisintético $12.000, sintético $25.000).
- **Reparación:** $20.000 por hora + recargo del sistema (motor $40.000, frenos $15.000, suspensión $20.000, transmisión $55.000).
- **Revisión eléctrica:** $18.000 + $7.000 por punto + recargo de complejidad (básico $0, intermedio $10.000, avanzado $25.000).

## Comportamiento común (C3)
Interfaz **Garantizable** (`getDiasGarantia()`): la comparten Mantención (30 días) y Reparación (90 días). La Revisión eléctrica no ofrece garantía.

## Entidad relacionada (C4)
**Cliente** (RUT válido con dígito verificador, nombre completo, teléfono de 9 dígitos). Un cliente puede tener muchos vehículos y,
por lo tanto, muchas órdenes. El vehículo se guarda en su propia tabla (identificado por patente) para no repetir datos.

## Identificador único (C5)
Código de orden con formato **OT-0000** (OT- más 4 dígitos). Ejemplos válidos: `OT-0001`, `OT-0125`. No se repite y no se puede editar una vez registrado.

## Estados, en orden (C6)
Ingresada → En reparación → Lista para retiro → Entregada (se registra en *Ingresada*).

## Variantes (R2 y R3)
- R2: como máximo **4 órdenes por cliente**.
- R3: como máximo **8 mantenciones, 6 reparaciones y 4 revisiones** sin entregar.
