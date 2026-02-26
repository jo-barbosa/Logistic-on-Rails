import re
from pathlib import Path

import pandas as pd
import datetime

# ======================================================
# CONFIG
# ======================================================

BASE_DIR = Path(__file__).resolve().parent
XLS_PATH = BASE_DIR / "Dataset_Sprint_2_v0a.xlsx"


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
      - time_val: string, datetime, Timestamp, datetime.time
    """
    d = pd.to_datetime(date_val, dayfirst=True)

    t = time_val
    if isinstance(t, datetime.time):
        # já é time, usa assim
        pass
    elif isinstance(t, (datetime.datetime, pd.Timestamp)):
        # datetime completo -> extrai time
        t = t.time()
    else:
        # string ou outro -> força conversão
        t = pd.to_datetime(t).time()

    return pd.Timestamp.combine(d.date(), t)

def to_int_loco_id(val):
    if pd.isna(val) or val == "":
        return None

    # Se vier como float sem decimais reais — ex: 5461.0
    if isinstance(val, float) and val.is_integer():
        return int(val)

    # Caso contrário, tratar como string
    s = str(val).strip()

    # Se tiver ".", mas a parte depois do ponto for só zeros → remover
    if "." in s:
        left, right = s.split(".", 1)
        if right.strip("0") == "":  # só zeros
            return int(left)

    # Se for formato '335.001', manter os dígitos
    s = s.replace(".", "")

    try:
        return int(s)
    except:
        return None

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
# ======================================================

df_wagon_model_raw = pd.read_excel(xls, "Wagon Model").applymap(clean_str)

# WagonType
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

# WagonModel
map_gauge_mm_to_id = {
    row["WidthMm"]: row["GaugeId"]
    for _, row in df_gauge.iterrows()
}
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
    if wm_id is None:
        continue

    model_name = r.get("Model")
    maker_name = r.get("Maker")
    n_bogies = r.get("Number Bogies")
    bogies_name = r.get("Bogies")
    length_mm = r.get("Length")
    width_mm = r.get("Width")
    height_mm = r.get("Height")
    weight_t = r.get("Weight (t)")
    max_speed = r.get("Max Speed")
    payload_t = r.get("Payload (t)")
    volume_m3 = r.get("Volume (m3)")
    type_name = r.get("Type")
    bitola_mm = r.get("Bitola")

    rows_wagon_model.append({
        "WagonModelId": wm_id,
        "GaugeId": map_gauge_mm_to_id.get(bitola_mm),
        "BogieTypeId": map_bogie_name_to_id.get(bogies_name),
        "MakeId": map_make_name_to_id.get(maker_name),
        "WagonModelName": model_name,
        "NumberOfBogies": n_bogies,
        "LengthMM": length_mm,
        "WidthMM": width_mm,
        "HeightMM": height_mm,
        "WeightT": weight_t,
        "MaxSpeed": max_speed,
        "PayloadCapacityT": payload_t,
        "VolumeCapacityM3": volume_m3,
        "WagonTypeId": map_wagon_type_name_to_id.get(type_name)
    })

df_wagon_model = pd.DataFrame(rows_wagon_model)[[
    "WagonModelId",
    "GaugeId",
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

df_wagon_model["MakeId"] = df_wagon_model["MakeId"].astype("Int64")

map_modelname_to_wmid = {
    row["WagonModelName"]: row["WagonModelId"]
    for _, row in df_wagon_model.iterrows()
}

# Wagon
df_wagon_raw = pd.read_excel(xls, "Wagon").applymap(clean_str)

rows_wagon = []

for idx, r in df_wagon_raw.reset_index(drop=True).iterrows():
    wagon_id = idx + 1
    number_str = r["Number"]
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
# 5) LOCOMOTIVE MODEL / LOCOMOTIVE / SUBTIPOS
# ======================================================

df_loco_raw = pd.read_excel(xls, "Locomotive").applymap(clean_str)

map_make = {row["MakeName"]: row["MakeId"] for _, row in df_make.iterrows()}
map_bogie = {row["BogieTypeName"]: row["BogieTypeId"] for _, row in df_bogietype.iterrows()}
gauge_id_map = dict(zip(df_gauge["WidthMm"], df_gauge["GaugeId"]))
corp_id_map = dict(zip(df_corporation["ShortName"], df_corporation["CorporationId"]))

# LocomotiveModel
cols_modelo = [
    "Make", "Model", "Number Bogies", "Bogies", "Power",
    "Length", "Width", "Height", "Weight (t)",
    "Max Speed", "Operational Speed", "Traction (KN)", "Gauge"
]

df_locomodel_src = (
    df_loco_raw
    .drop_duplicates(subset=cols_modelo)
    .reset_index(drop=True)
)

rows_locomodel = []

for idx, r in df_locomodel_src.iterrows():
    model_id = idx + 1
    make_name = r["Make"]
    model_name = r["Model"]

    n_bogies = r["Number Bogies"]
    bogie_name = r["Bogies"]

    power_kw = r["Power"]
    length_m = r["Length"]
    width_m = r["Width"]
    height_m = r["Height"]
    weight_t = r["Weight (t)"]
    max_speed = r["Max Speed"]
    oper_speed = r["Operational Speed"]
    traction = r["Traction (KN)"]
    gauge_val = r["Gauge"]

    make_id = map_make.get(make_name)
    bogie_id = map_bogie.get(bogie_name)
    gauge_id = gauge_id_map.get(gauge_val)

    rows_locomodel.append({
        "ModelId": model_id,
        "LocomotiveMakeMakeId": make_id,
        "BogieTypeId": bogie_id,
        "ModelName": model_name,
        "PowerKw": power_kw,
        "MaxSpeed": max_speed,
        "LengthM": length_m,
        "WidthM": width_m,
        "HeightM": height_m,
        "WeightT": weight_t,
        "NumberOfBogies": n_bogies,
        "OperationalSpeedKmH": oper_speed,
        "TractionKN": traction,
        "GaugeId": gauge_id
    })

df_locomotive_model = pd.DataFrame(rows_locomodel)

for c in [
    "ModelId", "LocomotiveMakeMakeId", "BogieTypeId",
    "GaugeId", "NumberOfBogies", "MaxSpeed"
]:
    df_locomotive_model[c] = df_locomotive_model[c].astype("Int64")

for c in ["PowerKw", "LengthM", "WidthM", "HeightM", "WeightT",
          "OperationalSpeedKmH", "TractionKN"]:
    df_locomotive_model[c] = pd.to_numeric(df_locomotive_model[c], errors="coerce")

df_locomotive_model = df_locomotive_model[[
    "ModelId",
    "LocomotiveMakeMakeId",
    "BogieTypeId",
    "ModelName",
    "PowerKw",
    "MaxSpeed",
    "LengthM",
    "WidthM",
    "HeightM",
    "WeightT",
    "NumberOfBogies",
    "OperationalSpeedKmH",
    "TractionKN",
    "GaugeId"
]]

# mapa (Make, Model) -> ModelId
map_locomodel_to_mid = {}
for idx, r in df_locomodel_src.iterrows():
    key = (r["Make"], r["Model"])
    model_id = idx + 1
    map_locomodel_to_mid[key] = model_id

# Locomotive + subtipos
rows_loco = []
rows_loco_elec = []
rows_loco_diesel = []

for _, r in df_loco_raw.iterrows():
    raw_number = r["Number"]
    loco_id = to_int_loco_id(raw_number)
    name = r.get("Name", None)
    make_name = r["Make"]
    model_name = r["Model"]
    service_year = r["Service"]
    total_weight = r["Weight (t)"]
    operator_name = r["Operator"]
    loco_type = (r.get("Type") or "").strip()

    voltage_str = r.get("Voltage", "")
    freq_str = r.get("Frequency", "")
    fuel_str = r.get("Fuel (l)", "")

    model_id = map_locomodel_to_mid.get((make_name, model_name))
    corp_id = corp_id_map.get(operator_name)

    rows_loco.append({
        "LocoId": loco_id,
        "CorporationCorporationId": corp_id,
        "ModelId": model_id,
        "YearInService": service_year,
        "TotalWeightT": total_weight,
        "Name": name
    })

    if loco_type.lower() == "electric":
        voltage_kv = extract_first_int(voltage_str)
        freq_hz = extract_first_int(freq_str)

        rows_loco_elec.append({
            "LocoEletricId": len(rows_loco_elec) + 1,
            "LocoId": loco_id,
            "VoltageKv": voltage_kv,
            "FrequencyHz": freq_hz
        })

    elif loco_type.lower() == "diesel":
        fuel_cap = fuel_str

        rows_loco_diesel.append({
            "LocoDieselId": len(rows_loco_diesel) + 1,
            "LocomotiveLocoId": loco_id,
            "FuelCapacityL": fuel_cap
        })

df_locomotive = pd.DataFrame(rows_loco)
df_loco_elec = pd.DataFrame(rows_loco_elec)
df_loco_diesel = pd.DataFrame(rows_loco_diesel)

df_locomotive["LocoId"] = df_locomotive["LocoId"].apply(to_int_loco_id)
df_locomotive["YearInService"] = pd.to_numeric(df_locomotive["YearInService"], errors="coerce")
df_locomotive["CorporationId"] = pd.to_numeric(df_locomotive["CorporationId"], errors="coerce")
df_locomotive["ModelId"] = pd.to_numeric(df_locomotive["ModelId"], errors="coerce")

for c in ["LocoId", "CorporationId", "ModelId", "YearInService"]:
    df_locomotive[c] = df_locomotive[c].astype("Int64")

if not df_loco_elec.empty:
    for c in ["LocoEletricId", "LocomotiveLocoId"]:
        df_loco_elec[c] = df_loco_elec[c].astype("Int64")

if not df_loco_diesel.empty:
    for c in ["LocoDieselId", "LocomotiveLocoId", "FuelCapacityL"]:
        df_loco_diesel[c] = df_loco_diesel[c].astype("Int64")

df_locomotive = df_locomotive[[
    "LocoId",
    "CorporationId",
    "ModelId",
    "YearInService",
    "TotalWeightT",
    "Name"
]]

df_loco_elec = df_loco_elec[[
    "LocoEletricId",
    "LocomotiveLocoId",
    "VoltageKv",
    "FrequencyHz"
]]

df_loco_diesel = df_loco_diesel[[
    "LocoDieselId",
    "LocomotiveLocoId",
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


# ======================================================
# 7) TRAIN / TRAIN-FREIGHT / TRAIN-LOCO / ROUTE / ROUTE-SEGMENT
# ======================================================

corp_id_map = dict(zip(df_corporation["ShortName"], df_corporation["CorporationId"]))

df_train_src = pd.read_excel(xls, "Train").applymap(clean_str)

# Train
rows_train = []
for _, r in df_train_src.iterrows():
    tid = int(r["ID"])
    operator_name = r.get("Operator")
    corporation_id = corp_id_map.get(operator_name)

    rows_train.append({
        "TrainId": tid,
        "Code": f"TR_{tid}",
        "CorporationId": corporation_id
    })

df_train = pd.DataFrame(rows_train)
df_train["TrainId"] = df_train["TrainId"].astype("Int64")
df_train["CorporationId"] = df_train["CorporationId"].astype("Int64")

# TrainFreight
rows_tf = []
tf_id = 1

for _, r in df_train_src.iterrows():
    train_id = int(r["ID"])
    start_dt = r["Date"]

    for freight in split_clean(r["Freight"]):
        rows_tf.append({
            "TrainFreightId": tf_id,
            "StartDate": start_dt,
            "FreightId": int(freight),
            "TrainId": train_id,
            "EndDate": pd.NaT
        })
        tf_id += 1

df_train_freight = pd.DataFrame(rows_tf)

# TrainLocomotive
rows_tl = []
tl_id = 1

for _, r in df_train_src.iterrows():
    train_id = int(r["ID"])
    start_dt = r["Date"]

    for loco_raw in split_clean(r["Locomotive"]):
        loco_id = to_int_loco_id(loco_raw)
        if loco_id is None:
            continue

        rows_tl.append({
            "TrainLocomotiveID": tl_id,
            "StartDate": start_dt,
            "EndDate": pd.NaT,
            "LocoId": loco_id,
            "TrainId": train_id
        })
        tl_id += 1

df_train_loco = pd.DataFrame(rows_tl)

# Route
route_map = {}
rows_route = []

for idx, r in df_train_src.iterrows():
    route_id = idx + 1
    train_id = int(r["ID"])

    route_map[train_id] = route_id

    rows_route.append({
        "RouteId": route_id,
        "Name": f"Route_{route_id}"
    })

df_route = pd.DataFrame(rows_route)
df_route["RouteId"] = df_route["RouteId"].astype("Int64")

# RouteSegment
map_line = {(row.NodeIdA, row.NodeIdB): row.LineId for _, row in df_rail_line.iterrows()}
map_line_rev = {(row.NodeIdB, row.NodeIdA): row.LineId for _, row in df_rail_line.iterrows()}

rows_rs = []

for _, r in df_train_src.iterrows():
    train_id = int(r["ID"])
    route_id = route_map[train_id]

    nodes = split_nodes(r["Path"])
    seq = 1

    for i in range(len(nodes) - 1):
        A = nodes[i]
        B = nodes[i + 1]

        direction = None

        # 1) tenta A->B (direção "natural")
        line_id = map_line.get((A, B))
        if line_id is not None:
            direction = "A2B"
        else:
            # 2) tenta B->A (direção inversa)
            line_id = map_line_rev.get((A, B))
            if line_id is not None:
                direction = "B2A"

        if line_id is None:
            raise Exception(f"Sem RailLine entre Node {A} -> Node {B}")

        # último segmento da rota? se sim, obrigatoriamente pára no Node B
        is_last_segment = (i == len(nodes) - 2)
        stop_at_b = 1 if is_last_segment else 0

        rows_rs.append({
            "RouteSegmentId": len(rows_rs) + 1,
            "LineId": int(line_id),
            "RouteId": route_id,
            "SeqNo": seq,
            "StopAtNodB": stop_at_b,
            "Direction": direction
        })
        seq += 1

df_route_segment = pd.DataFrame(rows_rs)

# ======================================================
# 8) SCHEDULE
# ======================================================

rows_schedule = []

for idx, r in df_train_src.iterrows():
    train_id = int(r["ID"])
    route_id = route_map[train_id]

    dt = date_time_to_datetime(r["Date"], r["Time"])

    rows_schedule.append({
        "ScheduleId": idx + 1,
        "TrainId": train_id,
        "RouteId": route_id,
        "DepartureTime": dt
    })

df_schedule = pd.DataFrame(rows_schedule)

# ======================================================
#  GERAR FICHEIRO .SQL COM TODOS OS INSERTS
# ======================================================

def main():
    """
    Gera um ficheiro 'USBD22-InsertData.sql' com todos os INSERTs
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

    # Freight
    add_table("Freight", "Freight", df_freight)
    add_table("FreightWagon", "FreightWagon", df_freight_wagon)

    # Train / Route
    add_table("Train", "Train", df_train)
    add_table("TrainFreight", "TrainFreight", df_train_freight)
    add_table("TrainLocomotive", "TrainLocomotive", df_train_loco)
    add_table("Route", "Route", df_route)
    add_table("RouteSegment", "RouteSegment", df_route_segment)

    # Schedule
    add_table("Schedule", "Schedule", df_schedule)

    sql_text = "\n".join(sections)

    out_path = BASE_DIR / "USBD22-InsertData.sql"
    out_path.write_text(sql_text, encoding="utf-8")

    print(f"Ficheiro SQL gerado: {out_path}")


if __name__ == "__main__":
    main()
