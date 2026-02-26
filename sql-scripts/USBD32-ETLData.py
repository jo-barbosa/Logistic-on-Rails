import re
from pathlib import Path

import pandas as pd
import datetime

# ======================================================
# CONFIG
# ======================================================

BASE_DIR = Path(__file__).resolve().parent
XLS_PATH = BASE_DIR / "Dataset_Sprint_3_v0a.xlsx"


# ======================================================
# FUNÇÕES UTILITÁRIAS
# ======================================================

def clean_str(x):
    """
    Limpa tabs, quebras de linha e espaços nas pontas.
    Se x não for string, devolve tal como está.
    """
    if isinstance(x, str):
        return x.replace("\t", "").replace("\n", "").strip()
    return x


def q(value):
    """
    Escapa strings para Oracle SQL, trata NULLs.
    """
    if value is None or (isinstance(value, float) and pd.isna(value)):
        return "NULL"
    s = str(value).replace("'", "''")
    return f"'{s}'"


def generate_inserts(df, table_name, column_order=None):
    """
    Gera texto SQL com INSERTs para todas as linhas de um DataFrame.
    """
    if column_order is None:
        column_order = list(df.columns)

    inserts = []
    cols_sql = ", ".join(column_order)

    for _, row in df.iterrows():
        vals = []
        for col in column_order:
            v = clean_str(row[col])
            if isinstance(v, (int, float)) and not pd.isna(v):
                # Se for número inteiro, não meter .0
                vals.append(str(int(v)) if float(v).is_integer() else str(v))
            else:
                vals.append(q(v))
        values_sql = ", ".join(vals)
        inserts.append(f"INSERT INTO {table_name} ({cols_sql}) VALUES ({values_sql});")

    return "\n".join(inserts)


def map_tracktype(n):
    """
    Mapeia número de vias para TrackTypeId.
    1 via  -> 1 (Single)
    2,4,... -> 2 (Double)
    Outros -> None
    """
    try:
        n = int(n)
    except Exception:
        return None
    if n == 1:
        return 1
    if n % 2 == 0:
        return 2
    return None


def norm_wagon(s):
    """
    Normaliza o número do wagon (colapsa espaços).
    """
    if pd.isna(s) or s == "":
        return None
    s = str(s).strip()
    s = re.sub(r"\s+", " ", s)
    return s


def split_clean(s):
    """
    Divide strings tipo "1,2, 3" em lista ["1","2","3"].
    Se não tiver vírgulas, devolve lista com 1 elemento.
    """
    if pd.isna(s) or s == "":
        return []

    s = str(s)

    if "," not in s:
        return [s.strip()]

    return [x.strip() for x in s.split(",") if x.strip()]


def date_time_to_datetime(date_val, time_val):
    """
    Junta data + hora em Timestamp.
    Aceita:
      - date_val: string, datetime, Timestamp
      - time_val: string, datetime, Timestamp, datetime.time ou NaN
    """
    d = pd.to_datetime(date_val, dayfirst=True)

    # ⛑️ Proteção contra NaN / None
    if pd.isna(time_val):
        t = datetime.time(0, 0)  # default: 00:00
    else:
        t = time_val
        if isinstance(t, datetime.time):
            pass
        elif isinstance(t, (datetime.datetime, pd.Timestamp)):
            t = t.time()
        else:
            t = pd.to_datetime(t).time()

    return pd.Timestamp.combine(d.date(), t)


def extract_first_int(text):
    """
    Extrai o primeiro inteiro de uma string (ex: '25 KV' -> 25).
    """
    if pd.isna(text) or text == "":
        return None
    s = str(text)
    m = re.search(r"\d+", s)
    if not m:
        return None
    return int(m.group(0))


def split_nodes(s):
    """
    Divide o campo Path (ex: '12, 13,14') em lista de ints [12,13,14].
    """
    if pd.isna(s) or s == "":
        return []
    s = str(s)
    return [int(x.strip()) for x in s.split(",") if x.strip()]

def get_segment_direction(from_node: int, to_node: int, node_a: int, node_b: int) -> str:
    """
    Devolve 'A2B' se o sentido for A->B, 'B2A' se for B->A.
    Levanta ValueError se o par de nós não corresponder ao segmento.
    """
    if from_node == node_a and to_node == node_b:
        return "A2B"
    elif from_node == node_b and to_node == node_a:
        return "B2A"
    else:
        raise ValueError(
            f"Par de nós {from_node}->{to_node} não corresponde ao segmento {node_a}<->{node_b}"
        )


# ======================================================
# 1) TABELAS DEFAULT (LOOKUP)
# ======================================================

df_node_type = pd.DataFrame([
    {"NodeTypeId": 1, "Type": "Station"}
])

df_facility_type = pd.DataFrame([
    {"FacilityTypeId": 1, "Type": "Warehouse"},
    {"FacilityTypeId": 2, "Type": "Refrigerated Area"},
    {"FacilityTypeId": 3, "Type": "Grain Silo"}
])

df_track_type = pd.DataFrame([
    {"TrackTypeId": 1, "TypeName": "Single"},
    {"TrackTypeId": 2, "TypeName": "Double"}
])

df_corporation_role = pd.DataFrame([
    {"RoleId": 1, "RoleName": "Owner"},
    {"RoleId": 2, "RoleName": "Operator"}
])

df_gauge = pd.DataFrame([
    {"GaugeId": 1, "WidthMm": 1668, "Name": "Iberian gauge"},
    {"GaugeId": 2, "WidthMm": 1000, "Name": "Metre"},
    {"GaugeId": 3, "WidthMm": 1435, "Name": "Standard"},
    {"GaugeId": 4, "WidthMm": 1445, "Name": "Italian broad gauge"}
])

df_make = pd.DataFrame([
    {"MakeId": 1, "MakeName": "Siemens"},
    {"MakeId": 2, "MakeName": "Sorefame - Alsthom"},
    {"MakeId": 3, "MakeName": "Metalsines"},
    {"MakeId": 4, "MakeName": "Equimetal"},
    {"MakeId": 5, "MakeName": "Sepsa Cometna"},
    {"MakeId": 6, "MakeName": "Emef"},
    {"MakeId": 7, "MakeName": "Stadler"}
])

df_bogietype = pd.DataFrame([
    {"BogieTypeId": 1, "BogieTypeName": "Bo-Bo"},
    {"BogieTypeId": 2, "BogieTypeName": "Co-Co"},
    {"BogieTypeId": 3, "BogieTypeName": "Simples"},
    {"BogieTypeId": 4, "BogieTypeName": "Duplo"}
])

df_movingStatus = pd.DataFrame([
    {"MovingStatusId": 1, "Status": "Planned"},
    {"MovingStatusId": 2, "Status": "Canceled"},
    {"MovingStatusId": 3, "Status": "Delayed"},
    {"MovingStatusId": 4, "Status": "At Departure Station"},
    {"MovingStatusId": 5, "Status": "At Arrival Station"},
    {"MovingStatusId": 6, "Status": "In Transit"},
])


# ======================================================
# 2) FACILITY / NODES / CORPORATION
# ======================================================

xls = XLS_PATH

# Facility -> LineNode
df_facility = pd.read_excel(xls, "Facility").applymap(clean_str)
df_line_node = pd.DataFrame({
    "NodeId": df_facility["ID"].astype(int),
    "NodeTypeId": 1,
    "Name": df_facility["Name"],
})

# Owner / Operator -> Corporation
df_owner = pd.read_excel(xls, "Owner").applymap(clean_str)
df_operator = pd.read_excel(xls, "Operator").applymap(clean_str)

role_map = dict(zip(df_corporation_role["RoleName"], df_corporation_role["RoleId"]))

rows_corp = []

# Owner
for _, r in df_owner.iterrows():
    rows_corp.append({
        "Name": r["Name"],
        "ShortName": r["Short name"],
        "VATNumber": r.get("VATNumber", r.get("VAT")),
        "RoleId": role_map["Owner"],
    })

# Operator
for _, r in df_operator.iterrows():
    rows_corp.append({
        "Name": r["Name"],
        "ShortName": r["Short name"],
        "VATNumber": r.get("VATNumber", r.get("VAT")),
        "RoleId": role_map["Operator"],
    })

df_corporation = (
    pd.DataFrame(rows_corp)
    .drop_duplicates(subset=["ShortName"])
    .reset_index(drop=True)
)

df_corporation["CorporationId"] = df_corporation.index + 1
df_corporation = df_corporation[
    ["CorporationId", "RoleId", "Name", "ShortName", "VATNumber"]
]

corp_id_map = dict(zip(df_corporation["ShortName"], df_corporation["CorporationId"]))


# ======================================================
# 3) LINE / LINE SEGMENT
# ======================================================

# Line
df_line = pd.read_excel(xls, "Line").applymap(clean_str)

gauge_id_map = dict(zip(df_gauge["WidthMm"], df_gauge["GaugeId"]))

rows_line = []
for _, r in df_line.iterrows():
    line_id = int(r["ID"])
    name = r["Name"]
    owner = r["Owner"]
    node_a = int(r["Start ID"])
    node_b = int(r["End ID"])
    gauge_mm = int(r["Gauge"])

    corporation_id = corp_id_map[owner]
    gauge_id = gauge_id_map[gauge_mm]

    rows_line.append({
        "LineId": line_id,
        "NodeIdA": node_a,
        "NodeIdB": node_b,
        "CorporationId": corporation_id,
        "Name": name,
        "GaugeId": gauge_id
    })

df_rail_line = pd.DataFrame(rows_line)

# Segment -> LineSegment
df_segment = pd.read_excel(xls, "Segment").applymap(clean_str)

rows_ls = []

for _, r in df_segment.iterrows():
    seg_id = int(r["ID"])
    line_id = int(r["Line"])
    orig_seq = int(r["Order"])
    base_tracks = int(r["NumberTracks"])
    electrified = r["Electrified"]
    max_weight = float(r["Max Weight (kg/m)"])
    total_len = float(r["Length (m)"])

    siding_offset_start = r.get("Siding Position", 0)
    siding_length = r.get("Siding Length", 0)

    siding_offset_start = 0 if (pd.isna(siding_offset_start) or siding_offset_start == "") else float(siding_offset_start)
    siding_length = 0 if (pd.isna(siding_length) or siding_length == "") else float(siding_length)

    # Sem siding
    if siding_offset_start <= 0 or siding_length <= 0:
        rows_ls.append({
            "LineId": line_id,
            "Tracks": base_tracks,
            "Electrified": electrified,
            "MaxWeightKgM": max_weight,
            "LengthM": total_len,
            "OrigID": seg_id,
            "OrigSeq": orig_seq,
            "PartOrder": 0,
            "SegId": seg_id
        })
        continue

    # Com siding
    main1_len = siding_offset_start
    tail_len = total_len - siding_offset_start
    main2_len = tail_len - siding_length

    # antes do siding (usa ID original)
    if main1_len > 0:
        rows_ls.append({
            "LineId": line_id,
            "Tracks": base_tracks,
            "Electrified": electrified,
            "MaxWeightKgM": max_weight,
            "LengthM": main1_len,
            "OrigID": seg_id,
            "OrigSeq": orig_seq,
            "PartOrder": 1,
            "SegId": seg_id
        })

    # siding (novo ID)
    if siding_length > 0:
        rows_ls.append({
            "LineId": line_id,
            "Tracks": 2,  # siding tem sempre 2 vias
            "Electrified": electrified,
            "MaxWeightKgM": max_weight,
            "LengthM": siding_length,
            "OrigID": seg_id,
            "OrigSeq": orig_seq,
            "PartOrder": 2,
            "SegId": None
        })

    # depois do siding (novo ID)
    if main2_len > 0:
        rows_ls.append({
            "LineId": line_id,
            "Tracks": base_tracks,
            "Electrified": electrified,
            "MaxWeightKgM": max_weight,
            "LengthM": main2_len,
            "OrigID": seg_id,
            "OrigSeq": orig_seq,
            "PartOrder": 3,
            "SegId": None
        })

df_ls = pd.DataFrame(rows_ls)

# Atribuir IDs em falta
existing_ids = df_ls["SegId"].dropna().astype(int)
max_id = existing_ids.max() if not existing_ids.empty else 0

mask_missing = df_ls["SegId"].isna()
qtd_missing = mask_missing.sum()

if qtd_missing > 0:
    df_ls.loc[mask_missing, "SegId"] = range(max_id + 1, max_id + 1 + qtd_missing)

df_ls["SegId"] = df_ls["SegId"].astype(int)
df_ls["LineSegmentId"] = df_ls["SegId"]
df_ls["TrackTypeId"] = df_ls["Tracks"].apply(map_tracktype)

df_ls["IsElectrified"] = df_ls["Electrified"].apply(
    lambda x: 1 if str(x).strip().upper() in ("Y", "YES", "SIM") else 0
)

df_ls = df_ls.sort_values(["LineId", "OrigSeq", "PartOrder"]).reset_index(drop=True)
df_ls["SeqNo"] = df_ls.groupby("LineId").cumcount() + 1

df_line_segment = df_ls[[
    "LineSegmentId",
    "TrackTypeId",
    "LineId",
    "IsElectrified",
    "LengthM",
    "MaxWeightKgM",
    "SeqNo"
]]


# ======================================================
# 4) WAGON TYPE / WAGON MODEL / WAGON
#     (New model – no GaugeId in WagonModel)
#     Gauge handled via WagonGauge (N:N)
# ======================================================

# ------------------------------------------------------
# WagonType
# ------------------------------------------------------

df_wagon_model_raw = pd.read_excel(xls, "Wagon Model").applymap(clean_str)

type_names = (
    df_wagon_model_raw["Type"]
    .dropna()
    .map(lambda x: str(x).strip())
    .replace("", None)
    .dropna()
    .unique()
)

rows_wagon_type = []
for i, name in enumerate(sorted(type_names), start=1):
    rows_wagon_type.append({
        "WagonTypeId": i,
        "TypeName": name
    })

df_wagon_type = pd.DataFrame(rows_wagon_type)

map_wagon_type_name_to_id = {
    row["TypeName"]: row["WagonTypeId"]
    for _, row in df_wagon_type.iterrows()
}

# ------------------------------------------------------
# WagonModel  (NO GaugeId here)
# ------------------------------------------------------

map_bogie_name_to_id = {
    row["BogieTypeName"]: row["BogieTypeId"]
    for _, row in df_bogietype.iterrows()
}

map_make_name_to_id = {
    row["MakeName"]: row["MakeId"]
    for _, row in df_make.iterrows()
}

rows_wagon_model = []

for _, r in df_wagon_model_raw.iterrows():
    wm_id = r["ID"]
    if pd.isna(wm_id):
        continue

    rows_wagon_model.append({
        "WagonModelId": int(wm_id),
        "BogieTypeId": map_bogie_name_to_id.get(r.get("Bogies")),
        "MakeId": map_make_name_to_id.get(r.get("Maker")),
        "WagonModelName": r.get("Model"),
        "NumberOfBogies": r.get("Number Bogies"),
        "LengthMM": r.get("Length"),
        "WidthMM": r.get("Width"),
        "HeightMM": r.get("Height"),
        "WeightT": r.get("Weight (t)"),
        "MaxSpeed": r.get("Max Speed"),
        "PayloadCapacityT": r.get("Payload (t)"),
        "VolumeCapacityM3": r.get("Volume (m3)"),
        "WagonTypeId": map_wagon_type_name_to_id.get(r.get("Type"))
    })

df_wagon_model = pd.DataFrame(rows_wagon_model)[[
    "WagonModelId",
    "BogieTypeId",
    "MakeId",
    "WagonModelName",
    "NumberOfBogies",
    "LengthMM",
    "WidthMM",
    "HeightMM",
    "WeightT",
    "MaxSpeed",
    "PayloadCapacityT",
    "VolumeCapacityM3",
    "WagonTypeId"
]]

# ------------------------------------------------------
# WagonModel ↔ Gauge (N:N)  → WagonGauge
# ------------------------------------------------------

map_gauge_mm_to_id = {
    row["WidthMm"]: row["GaugeId"]
    for _, row in df_gauge.iterrows()
}

rows_wagon_gauge = []

for _, r in df_wagon_model_raw.iterrows():
    wm_id = r["ID"]
    bitola_mm = r.get("Bitola")

    if pd.isna(wm_id) or pd.isna(bitola_mm):
        continue

    gauge_id = map_gauge_mm_to_id.get(bitola_mm)
    if gauge_id is None:
        continue

    rows_wagon_gauge.append({
        "WagonModelId": int(wm_id),
        "GaugeId": int(gauge_id)
    })

df_wagon_gauge = (
    pd.DataFrame(rows_wagon_gauge)
    .drop_duplicates()
    .reset_index(drop=True)
)

# ------------------------------------------------------
# Wagon
# ------------------------------------------------------

df_wagon_raw = pd.read_excel(xls, "Wagon").applymap(clean_str)

map_modelname_to_wmid = {
    row["WagonModelName"]: row["WagonModelId"]
    for _, row in df_wagon_model.iterrows()
}

rows_wagon = []

for idx, r in df_wagon_raw.reset_index(drop=True).iterrows():
    wagon_id = idx + 1
    number_str = norm_wagon(r["Number"])
    model_name = r["Model"]
    operator_sn = r["Operator"]
    year_service = r["Service Year"]

    w_model_id = map_modelname_to_wmid.get(model_name)

    wtype_id = None
    if w_model_id is not None:
        wtype_id = int(
            df_wagon_model.loc[
                df_wagon_model["WagonModelId"] == w_model_id,
                "WagonTypeId"
            ].iloc[0]
        )

    rows_wagon.append({
        "WagonId": wagon_id,
        "WagonModelId": w_model_id,
        "CorporationId": corp_id_map.get(operator_sn),
        "WagonTypeId": wtype_id,
        "Nmber": number_str,
        "YearInService": year_service
    })

df_wagon = pd.DataFrame(rows_wagon)

for c in ["WagonId", "WagonModelId", "CorporationId", "WagonTypeId", "YearInService"]:
    df_wagon[c] = df_wagon[c].astype("Int64")

df_wagon = df_wagon[[
    "WagonId",
    "WagonModelId",
    "CorporationId",
    "WagonTypeId",
    "Nmber",
    "YearInService"
]]


# ======================================================
# 5) LOCOMOTIVE MODEL / LOCOMOTIVE / SUBTYPES
#     (New model – Gauge via LocoGauge, LocoId by ETL)
# ======================================================

df_loco_raw = pd.read_excel(xls, "Locomotive").applymap(clean_str)

map_make = {r["MakeName"]: r["MakeId"] for _, r in df_make.iterrows()}
map_bogie = {r["BogieTypeName"]: r["BogieTypeId"] for _, r in df_bogietype.iterrows()}
map_gauge = dict(zip(df_gauge["WidthMm"], df_gauge["GaugeId"]))
corp_id_map = dict(zip(df_corporation["ShortName"], df_corporation["CorporationId"]))

# ------------------------------------------------------
# LocomotiveModel
# ------------------------------------------------------

cols_model_identity = [
    "Make", "Model", "Number Bogies", "Bogies",
    "Power", "Length", "Width", "Height",
    "Weight (t)", "Max Speed",
    "Operational Speed", "Traction (KN)"
]

df_locomodel_src = (
    df_loco_raw
    .drop_duplicates(subset=cols_model_identity)
    .reset_index(drop=True)
)

rows_locomodel = []

for idx, r in df_locomodel_src.iterrows():
    model_id = idx + 1

    rows_locomodel.append({
        "ModelId": model_id,
        "MakeId": map_make.get(r["Make"]),
        "BogieTypeId": map_bogie.get(r["Bogies"]),
        "ModelName": r["Model"],
        "PowerKw": r["Power"],
        "MaxSpeed": r["Max Speed"],
        "LengthM": r["Length"],
        "WidthM": r["Width"],
        "HeightM": r["Height"],
        "WeightT": r["Weight (t)"],
        "NumberOfBogies": r["Number Bogies"],
        "OperationalSpeedKmH": r["Operational Speed"],
        "TractionKN": r["Traction (KN)"]
    })

df_locomotive_model = pd.DataFrame(rows_locomodel)

# ------------------------------------------------------
# LocomotiveModel ↔ Gauge (N:N) → LocoGauge
# ------------------------------------------------------

rows_loco_gauge = []

for idx, r in df_locomodel_src.iterrows():
    gauge_mm = r.get("Gauge")
    if pd.isna(gauge_mm):
        continue

    gauge_id = map_gauge.get(gauge_mm)
    if gauge_id is None:
        continue

    rows_loco_gauge.append({
        "LocomotiveModelId": idx + 1,
        "GaugeId": gauge_id
    })

df_loco_gauge = (
    pd.DataFrame(rows_loco_gauge)
    .drop_duplicates()
    .reset_index(drop=True)
)

# ------------------------------------------------------
# Map (Make, Model) → ModelId
# ------------------------------------------------------

map_locomodel_to_mid = {
    (r["Make"], r["Model"]): idx + 1
    for idx, r in df_locomodel_src.iterrows()
}

# ------------------------------------------------------
# Locomotive + subtypes
# ------------------------------------------------------

rows_loco = []
rows_loco_elec = []
rows_loco_diesel = []

loco_id = 1

for _, r in df_loco_raw.iterrows():
    raw_number = r["Number"]
    loco_type = (r.get("Type") or "").strip().lower()

    model_id = map_locomodel_to_mid.get((r["Make"], r["Model"]))
    corp_id = corp_id_map.get(r["Operator"])

    rows_loco.append({
        "LocoId": loco_id,
        "CorporationId": corp_id,
        "ModelId": model_id,
        "YearInService": r["Service"],
        "TotalWeightT": r["Weight (t)"],
        "Nmber": norm_wagon(raw_number),
        "Name": r.get("Name")
    })

    if loco_type == "electric":
        rows_loco_elec.append({
            "LocoEletricId": len(rows_loco_elec) + 1,
            "LocoId": loco_id,
            "VoltageKv": extract_first_int(r.get("Voltage")),
            "FrequencyHz": extract_first_int(r.get("Frequency"))
        })

    elif loco_type == "diesel":
        rows_loco_diesel.append({
            "LocoDieselId": len(rows_loco_diesel) + 1,
            "LocoId": loco_id,
            "FuelCapacityL": extract_first_int(r.get("Fuel (l)"))
        })

    loco_id += 1

df_locomotive = pd.DataFrame(rows_loco)
df_loco_elec = pd.DataFrame(rows_loco_elec)
df_loco_diesel = pd.DataFrame(rows_loco_diesel)

df_locomotive = df_locomotive[[
    "LocoId",
    "CorporationId",
    "ModelId",
    "YearInService",
    "TotalWeightT",
    "Nmber",
    "Name"
]]

if not df_loco_elec.empty:
    df_loco_elec = df_loco_elec[[
        "LocoEletricId",
        "LocoId",
        "VoltageKv",
        "FrequencyHz"
    ]]

if not df_loco_diesel.empty:
    df_loco_diesel = df_loco_diesel[[
        "LocoDieselId",
        "LocoId",
        "FuelCapacityL"
    ]]


# ======================================================
# 6) FREIGHT / FREIGHT-WAGON
# ======================================================

df_freight_src = pd.read_excel(xls, "Freights").applymap(clean_str)

rows_freight = []

for _, r in df_freight_src.reset_index(drop=True).iterrows():
    freight_id = r["ID"]
    nodeA_id = r["Origin"]
    nodeB_id = r["Destination"]

    start_date = pd.to_datetime(r["Date"])
    end_date = pd.to_datetime(r["EndDate"]) if pd.notna(r.get("EndDate")) and r["EndDate"] != "" else pd.NaT

    rows_freight.append({
        "FreightId": freight_id,
        "NodeA": nodeA_id,
        "NodeB": nodeB_id,
        "StartDate": start_date,
        "EndDate": end_date
    })

df_freight = pd.DataFrame(rows_freight)

df_freight["FreightId"] = df_freight["FreightId"].astype("Int64")
df_freight["NodeA"] = df_freight["NodeA"].astype("Int64")
df_freight["NodeB"] = df_freight["NodeB"].astype("Int64")

df_freight = df_freight[["FreightId", "NodeA", "NodeB", "StartDate", "EndDate"]]

# FreightWagon
df_fw = (
    df_freight_src
    .assign(WagonList=lambda d: d["Wagon(s)"].str.split(","))
    .explode("WagonList")
)

df_fw["Wagon_norm"] = df_fw["WagonList"].apply(norm_wagon)
df_fw["StartDate"] = df_fw["Date"]

df_fw = df_fw.merge(
    df_wagon[["WagonId", "Nmber"]],
    left_on="Wagon_norm",
    right_on="Nmber",
    how="left"
)

df_freight_wagon = (
    df_fw[["ID", "WagonId", "StartDate"]]
    .rename(columns={"ID": "FreightId"})
    .dropna(subset=["WagonId"])
    .reset_index(drop=True)
)

df_freight_wagon.insert(0, "FreightWagonId", range(1, len(df_freight_wagon) + 1))

df_freight_wagon["EndDate"] = None

df_freight_wagon = df_freight_wagon[[
    "FreightWagonId",
    "FreightId",
    "WagonId",
    "StartDate",
    "EndDate"
]]

# ======================================================
# 7) TRAIN / TRAIN-FREIGHT / TRAIN-LOCOMOTIVE / ROUTE / ROUTE-SEGMENT
#     (Aligned with new ETL-generated IDs)
# ======================================================

corp_id_map = dict(zip(df_corporation["ShortName"], df_corporation["CorporationId"]))

df_train_raw = pd.read_excel(xls, "Train").applymap(clean_str)
df_train_raw = df_train_raw.drop_duplicates(subset=["Code"])

# ------------------------------------------------------
# Train
# ------------------------------------------------------

rows_train = []
map_train_code_to_id = {}

train_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    operator_name = r.get("Operator")
    max_length = r.get("Max Length")

    if pd.isna(train_code):
        continue

    corp_id = corp_id_map.get(operator_name)

    rows_train.append({
        "TrainId": train_id,
        "CorporationId": corp_id,
        "Code": train_code,
        "MaxLength": max_length
    })

    map_train_code_to_id[train_code] = train_id
    train_id += 1

df_train = pd.DataFrame(rows_train)[[
    "TrainId",
    "CorporationId",
    "Code",
    "MaxLength"
]]

# ------------------------------------------------------
# TrainFreight (temporal)
# ------------------------------------------------------

rows_tf = []
tf_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    start_dt = r.get("Date")

    train_id = map_train_code_to_id.get(train_code)
    if train_id is None or pd.isna(start_dt):
        continue

    for freight in split_clean(r.get("Freight")):
        rows_tf.append({
            "TrainFreightId": tf_id,
            "StartDate": start_dt,
            "FreightId": int(freight),
            "TrainId": train_id,
            "EndDate": None
        })
        tf_id += 1

df_train_freight = pd.DataFrame(rows_tf)[[
    "TrainFreightId",
    "StartDate",
    "FreightId",
    "TrainId",
    "EndDate"
]]

# ------------------------------------------------------
# TrainLocomotive (temporal)
# ------------------------------------------------------

rows_tl = []
tl_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    start_dt = r.get("Date")

    train_id = map_train_code_to_id.get(train_code)
    if train_id is None or pd.isna(start_dt):
        continue

    for loco_nmber in split_clean(r.get("Locomotive")):
        loco_id_series = df_locomotive.loc[
            df_locomotive["Nmber"] == norm_wagon(loco_nmber),
            "LocoId"
        ]

        if loco_id_series.empty:
            raise Exception(f"Locomotive Nmber '{loco_nmber}' not found")

        rows_tl.append({
            "TrainLocomotiveID": tl_id,
            "StartDate": start_dt,
            "EndDate": None,
            "LocoId": int(loco_id_series.iloc[0]),
            "TrainId": train_id
        })
        tl_id += 1

df_train_loco = pd.DataFrame(rows_tl)[[
    "TrainLocomotiveID",
    "StartDate",
    "EndDate",
    "LocoId",
    "TrainId"
]]

# ------------------------------------------------------
# Route (1:1 with Train) – only if Path exists
# ------------------------------------------------------

rows_route = []
route_map = {}

route_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    path = r.get("Path")

    if pd.isna(train_code):
        continue

    if pd.isna(path):
        continue

    train_id = map_train_code_to_id.get(train_code)
    if train_id is None:
        continue

    rows_route.append({
        "RouteId": route_id,
        "Name": f"Route_{route_id}"
    })

    route_map[train_id] = route_id
    route_id += 1

df_route = pd.DataFrame(rows_route)[[
    "RouteId",
    "Name"
]]


# ------------------------------------------------------
# RouteSegment
# ------------------------------------------------------

map_line = {
    (row.NodeIdA, row.NodeIdB): row.LineId
    for _, row in df_rail_line.iterrows()
}
map_line_rev = {
    (row.NodeIdB, row.NodeIdA): row.LineId
    for _, row in df_rail_line.iterrows()
}

rows_rs = []
route_segment_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    path = r.get("Path")

    train_id = map_train_code_to_id.get(train_code)
    route_id = route_map.get(train_id)

    if train_id is None or route_id is None or pd.isna(path):
        continue

    nodes = split_nodes(path)
    seq = 1

    for i in range(len(nodes) - 1):
        A = nodes[i]
        B = nodes[i + 1]

        # try A -> B
        line_id = map_line.get((A, B))
        direction = "A2B"

        if line_id is None:
            # try B -> A
            line_id = map_line_rev.get((A, B))
            direction = "B2A"

        if line_id is None:
            raise Exception(f"No RailLine between Node {A} -> {B}")

        is_last = (i == len(nodes) - 2)
        stop_at_b = 1 if is_last else 0

        rows_rs.append({
            "RouteSegmentId": route_segment_id,
            "LineId": int(line_id),
            "RouteId": route_id,
            "SeqNo": seq,
            "StopAtNodB": stop_at_b,
            "Direction": direction
        })

        route_segment_id += 1
        seq += 1

df_route_segment = pd.DataFrame(rows_rs)[[
    "RouteSegmentId",
    "LineId",
    "RouteId",
    "SeqNo",
    "StopAtNodB",
    "Direction"
]]
# ======================================================
# 8) SCHEDULE
# ======================================================

# Assumimos que:
# - df_train_raw existe
# - map_train_code_to_id existe
# - route_map existe
# - df_movingStatus existe (lookup)
# - date_time_to_datetime() existe

# ------------------------------------------------------
# MovingStatus lookup
# ------------------------------------------------------

map_moving_status = {
    row["Status"]: row["MovingStatusId"]
    for _, row in df_movingStatus.iterrows()
}

# default status (ex: "PLANNED")
default_status_id = map_moving_status.get("PLANNED")

if default_status_id is None:
    raise Exception("MovingStatus 'PLANNED' not found")

# ------------------------------------------------------
# Schedule
# ------------------------------------------------------

rows_schedule = []
schedule_id = 1

for _, r in df_train_raw.iterrows():
    train_code = r.get("Code")
    date_val = r.get("Date")
    time_val = r.get("Time")

    if pd.isna(train_code) or pd.isna(date_val):
        continue

    train_id = map_train_code_to_id.get(train_code)
    route_id = route_map.get(train_id)

    if train_id is None or route_id is None:
        continue

    departure_dt = date_time_to_datetime(date_val, time_val)

    rows_schedule.append({
        "ScheduleId": schedule_id,
        "MovingStatusId": default_status_id,
        "TrainId": train_id,
        "RouteId": route_id,
        "DepartureTime": departure_dt,
        "ArrivalTime": None
    })

    schedule_id += 1

df_schedule = pd.DataFrame(rows_schedule)[[
    "ScheduleId",
    "MovingStatusId",
    "TrainId",
    "RouteId",
    "DepartureTime",
    "ArrivalTime"
]]

# ======================================================
#  GERAR FICHEIRO .SQL COM TODOS OS INSERTS
# ======================================================

def main():
    """
    Gera um ficheiro 'USBD32-InsertData.sql' com todos os INSERTs
    para as tabelas construídas acima.
    """
    sections = []

    def add_table(title, table_name, df, cols=None):
        if df is None or df.empty:
            return
        sections.append(f"-- =============================================")
        sections.append(f"-- {title}")
        sections.append(f"-- =============================================")
        sections.append(generate_inserts(df, table_name, cols))
        sections.append("")  # linha vazia

    # Lookups
    add_table("NodeType", "NodeType", df_node_type)
    add_table("FacilityType", "FacilityType", df_facility_type)
    add_table("TrackType", "TrackType", df_track_type)
    add_table("CorporationRole", "CorporationRole", df_corporation_role)
    add_table("Gauge", "Gauge", df_gauge)
    add_table("Make", "Make", df_make)
    add_table("BogieType", "BogieType", df_bogietype)
    add_table("MovingStatus", "MovingStatus", df_movingStatus)

    # Core
    add_table("LineNode", "LineNode", df_line_node)
    add_table("Corporation", "Corporation", df_corporation)
    add_table("RailLine", "RailLine", df_rail_line)
    add_table("LineSegment", "LineSegment", df_line_segment)

    # Wagon
    add_table("WagonType", "WagonType", df_wagon_type)
    add_table("WagonModel", "WagonModel", df_wagon_model)
    add_table("Wagon", "Wagon", df_wagon)

    # Locomotive
    add_table("LocomotiveModel", "LocomotiveModel", df_locomotive_model)
    add_table("Locomotive", "Locomotive", df_locomotive)
    add_table("LocomotiveElectric", "LocomotiveElectric", df_loco_elec)
    add_table("LocomotiveDiesel", "LocomotiveDiesel", df_loco_diesel)

    # Gauge associations
    add_table("WagonGauge", "WagonGauge", df_wagon_gauge)
    add_table("LocoGauge", "LocoGauge", df_loco_gauge)
    # Freight
    add_table("Freight", "Freight", df_freight)
    add_table("FreightWagon", "FreightWagon", df_freight_wagon)

    # Train / Route
    add_table("Train", "Train", df_train)
    add_table("TrainFreight", "TrainFreight", df_train_freight)
    add_table("TrainLocomotive", "TrainLocomotive", df_train_loco)
    add_table("Route", "PlannedRoute", df_route)
    add_table("RouteSegment", "RouteSegment", df_route_segment)

    # Schedule
    add_table("Schedule", "Schedule", df_schedule)

    sql_text = "\n".join(sections)

    out_path = BASE_DIR / "USBD32-InsertData.sql"
    out_path.write_text(sql_text, encoding="utf-8")

    print(f"Ficheiro SQL gerado: {out_path}")


if __name__ == "__main__":
    main()
