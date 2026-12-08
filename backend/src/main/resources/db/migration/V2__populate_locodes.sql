-- Populate LOCODE values for Tunisian ports
-- LOCODE (UN/LOCODE) is a standard code for identifying ports and other locations

UPDATE ports SET locode = 'TNRDS' WHERE code_port = 'RD';  -- Radès
UPDATE ports SET locode = 'TNSFA' WHERE code_port = 'SF';  -- Sfax
UPDATE ports SET locode = 'TNLGN' WHERE code_port = 'LG';  -- La Goulette (Tunis)
UPDATE ports SET locode = 'TNGAE' WHERE code_port = 'GB';  -- Gabès
UPDATE ports SET locode = 'TNSUS' WHERE code_port = 'SS';  -- Sousse
UPDATE ports SET locode = 'TNBIZ' WHERE code_port = 'BZ';  -- Bizerte
UPDATE ports SET locode = 'TNZAR' WHERE code_port = 'ZZ';  -- Zarzis
