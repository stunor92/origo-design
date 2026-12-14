# Bilder

`skog.jpg` — høstskog med orienteringspost, 1600 × 678. Hovedbildet i OriGo, det samme som `forest.jpg` i OriGo-appen.

`kart.jpg` — oppdiktet orienteringskart under arbeid, 1600 × 678. Hovedbildet i OriGo Kart: kartet under arbeid, der høyre del ennå bare er grunnlaget (laserskyggen med det gamle kartet dempet oppå) og en høydekurve er halvveis tegnet, med punktene og pennen i rødt, merkefargen til Kart. Terrenget finnes ikke: kartet er tegnet av `scripts/draw-map.py`, så ingen har rettighetene til det og det kan tegnes på nytt med andre valg.

`loype.jpg` — det samme kartet ferdig tegnet, med en løype i løypelilla, 1600 × 678. Hovedbildet i OriGo Løype. Tegnes av det samme skriptet.

`arrangor.jpg` — arenaen på løpsdagen, 1600 × 678. Hovedbildet i OriGo Arrangør: en glenne ved skogkanten med telt og målbue i mose, merkefargen til Arrangør, postflagg i målfållen, en løper på vei inn i mål og tidtakingen under teltet foran. Tegnes av `scripts/draw-scenes.py`.

`arkiv.jpg` — klubbens arkivhylle, 1600 × 678. Hovedbildet i OriGo Arkiv: permer i petrol, merkefargen til Arkiv, og grått, en arkiveske, kartruller og brettede kart, og et ark som er tatt ut av en åpen perm. Etikettene og arket har grå streker, så bildet har ingenting som må oversettes. Tegnes av det samme skriptet.

Bruk: forsider og seksjonsskiller. Bildene er brede og panoramaformet, så de tåler beskjæring i høyden, men ikke i bredden — posten i skogsbildet, løypa, pennen, arenaen og hylla står til høyre og er motivets tyngdepunkt, og venstre side er fri for tekst.

Legg alltid en mørk gradient over den delen som skal bære tekst, og sjekk at hvit tekst holder 4.5:1 mot de lyseste partiene i bildet. På seksjonsskiller tones hele bildet ned til rundt 30 % lysstyrke. Kartene og de tegnede scenene er lysere enn skogen, så gradienten må være minst like mørk der.

I appene: `design/composeResources/drawable/brand_photo_<merkevare>.jpg` er kopier av bildene her, som `brandPhoto` gir og landingssiden på web (`WebLanding`) viser med toningen beskrevet over. Endres et bilde her, kopieres det dit i samme endring; `WebLandingTest` feiler ellers.
