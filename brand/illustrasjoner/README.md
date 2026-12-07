# Illustrasjoner

`utstyr/` er tegningene av utstyret med forklarende tekst, slik OriGos hjelpesider viser dem. De er
generert av `scripts/equipment-illustrations.py`, som også lager vektortegningene uten tekst til appene
(`design/composeResources/drawable/equipment_*.xml`). Endre tegningen i skriptet og kjør det på nytt:

    python3 scripts/equipment-illustrations.py

OriGo henter SVG-ene fra versjonen den bruker, med `scripts/origo-design-help-images.py` der.
