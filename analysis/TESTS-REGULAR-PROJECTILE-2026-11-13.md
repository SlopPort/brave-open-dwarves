# C-34: dokładne trafienia w zwykłych przeciwników

EXE4168cd..41693a jest wspólne dla aktorów: width/height(mode0), środek pionowyfeet-H/2 i ostre granice sum połówek obu prostokątów. Gettery typów2..6 potwierdzają odpowiednio64x25(40ef80/40efb0),44x54(406e60/406e90),92x105(40e7b0/40e7e0),96x90(40de90/40dec0),64x32(409c60/409c90).

Usunięto stary fallback zwykłych przeciwników z marginesem7/8px i innym środkiem pionowym. Wszystkie obsługiwane typy2..6/8..12 przechodzą przez ten sam helper geometrii, z natywnymi getterami i pełnymi wymiarami pocisków.

- Nowa regresja wykryła błąd przed zmianą: [oczekiwana porażka](regular-projectile-before.txt).
- Po zmianie pełny PC PASS880000 kroków/55 map: [log](regular-projectile-desktop.txt).20 przypadków: pięć typów, dwie osie, tuż wewnątrz/na ostrej granicy. Typ1 pocisku65x34. Każdy sprawdza HP i pochłonięcie. Sceny mają nieaktywną fazę1s, która nie wyklucza trafień w EXE; eliminuje ruch AI w teście granicy.
- Huawei263 PASS bez FAIL/Exception: pięć nowych grup, każda obejmuje cztery granice typu. [Log](huawei-037-regular-projectile-device-tests.txt). Syntetyczne sceny na danych mapy, bez nowej ręcznej walki i oceny obrazów.
- ReachReport42/55: [log](regular-projectile-reach.txt).
- APK zachowany i zainstalowany: dist/Brave-Open-Dwarves-0.37-regular-projectile.apk, manifest0.37.0/zapisv24. SHA256 `95F3AB1E2639CFD7C3EE90027E1357D9520A655798BBA545138441AA51605733`. Podpisy v1/v2/v3 poprawne. ZIP tylko manifest/dex/trzy podpisy, brak oryginalnych zasobów. Starsze APK zachowane.

C-34 wykonano w zakresie prostokątów. Nie zamyka całej kolejności pocisków, efektów/audio ani migracji współrzędnychF-02/F-03. Pełna kampania/ręczne porównanie i0.38 nadal nieukończone. Fuzz nie musi obserwować wszystkich typów pocisków; przypadki graniczne sprawdzają oddzielne testy.
