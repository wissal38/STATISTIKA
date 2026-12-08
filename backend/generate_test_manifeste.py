#!/usr/bin/env python3
"""
Generate test Excel file for manifest import with 4 sheets:
- Manifestes
- Lignes Manifestes
- Unites Charge
- Passagers
"""

import openpyxl
from openpyxl import Workbook
from datetime import datetime, date

def create_test_manifeste_excel():
    wb = Workbook()
    
    # Remove default sheet
    wb.remove(wb.active)
    
    # ============================================
    # SHEET 1: Manifestes
    # ============================================
    ws_manifestes = wb.create_sheet("Manifestes")
    headers_manifestes = [
        "manNum", "escaleRef", "nPort", "codeTypeMan", "codeConsignataire",
        "autCode", "nbrLignes", "dateDebut", "dateFin", "codeMaj",
        "codeBureau", "codeEntreprise", "dateFopMan", "codeConcessionnaire"
    ]
    ws_manifestes.append(headers_manifestes)
    
    # Sample manifest data
    manifestes_data = [
        ["MAN001", "97557", "PORT001", "IM", "CNS001", "AUTH001", 5, date(2024, 1, 15), date(2024, 1, 16), "MAJ", "BUR01", "ENT01", date(2024, 1, 15), "CONC01"],
        ["MAN002", "95164", "PORT002", "EX", "CNS002", "AUTH002", 3, date(2024, 1, 20), date(2024, 1, 21), "MAJ", "BUR02", "ENT02", date(2024, 1, 20), "CONC02"],
        ["MAN003", "95177", "PORT003", "IM", "CNS003", "AUTH003", 4, date(2024, 2, 1), date(2024, 2, 2), "MAJ", "BUR03", "ENT03", date(2024, 2, 1), "CONC03"],
    ]
    for row in manifestes_data:
        ws_manifestes.append(row)
    
    # ============================================
    # SHEET 2: Lignes Manifestes
    # ============================================
    ws_lignes = wb.create_sheet("Lignes Manifestes")
    headers_lignes = [
        "manNum", "lmanId", "typeMarchandise", "codeNSH", "poidsBrut",
        "poidsNet", "nbColis", "unitePoids", "categMarchandise", "nomDestinataire"
    ]
    ws_lignes.append(headers_lignes)
    
    lignes_data = [
        ["MAN001", "L001", "HYD", "27", 50000, 48000, 1, "TONNES", "Combustibles", "Client A"],
        ["MAN001", "L002", "CN", "27", 25000, 23000, 10, "TONNES", "Conteneurs", "Client B"],
        ["MAN002", "L001", "TR", "87", 15000, 14000, 5, "TONNES", "Vehicules", "Client C"],
        ["MAN003", "L001", "GENERAL", "10", 8000, 7500, 20, "TONNES", "General", "Client D"],
    ]
    for row in lignes_data:
        ws_lignes.append(row)
    
    # ============================================
    # SHEET 3: Unites Charge
    # ============================================
    ws_unites = wb.create_sheet("Unites Charge")
    headers_unites = [
        "manNum", "lmanId", "numEqui", "tequipCode", "codeZone",
        "codeTailleEq", "tare", "etat", "dateEtat"
    ]
    ws_unites.append(headers_unites)
    
    unites_data = [
        ["MAN001", "L002", "CONT001", "20", "A1", "40", 2500, "OK", datetime(2024, 1, 15, 10, 30)],
        ["MAN001", "L002", "CONT002", "20", "A2", "40", 2600, "OK", datetime(2024, 1, 15, 11, 0)],
        ["MAN002", "L001", "TRUCK001", "TRL", "B1", "STD", 5000, "OK", datetime(2024, 1, 20, 9, 0)],
        ["MAN003", "L001", "PALLET001", "PAL", "C1", "STD", 100, "OK", datetime(2024, 2, 1, 14, 0)],
    ]
    for row in unites_data:
        ws_unites.append(row)
    
    # ============================================
    # SHEET 4: Passagers
    # ============================================
    ws_passagers = wb.create_sheet("Passagers")
    headers_passagers = [
        "escaleRef", "numPasseport", "nom", "prenoms", "dateNaissance",
        "nationalite", "typePassager", "sexe"
    ]
    ws_passagers.append(headers_passagers)
    
    passagers_data = [
        ["97557", "PASS001", "DUPONT", "Jean", date(1980, 5, 15), "FR", "TRANSIT", "M"],
        ["95164", "PASS002", "SMITH", "John", date(1975, 8, 20), "US", "EMBARQUEMENT", "F"],
        ["95177", "PASS003", "MULLER", "Hans", date(1985, 12, 10), "DE", "TRANSIT", "M"],
    ]
    for row in passagers_data:
        ws_passagers.append(row)
    
    # Save the workbook
    output_file = "test-manifeste-import.xlsx"
    wb.save(output_file)
    print(f"Test manifeste Excel file created: {output_file}")
    print(f"Contains 4 sheets: {[sheet.title for sheet in wb.worksheets]}")

if __name__ == "__main__":
    create_test_manifeste_excel()
