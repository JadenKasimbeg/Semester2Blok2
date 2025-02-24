### Samenwerkingscontract

## Namen van de projectleden
1. Jaden Kasimberg
2. Jody Sowidjojo
3. Jaydan Lynch
4. Kyran
 
 ## Groepsregels
**Doelstelling:** Het doel van het project is om een EU-website te creëren die in staat is de gebruiker inzicht te geven
bij de stand van zaken van de verkiezingen. 

**Werktijden:** Wij hebben afgesproken dat wij individueel tijdens contactmomenten samenwerken aan de door ons uitgekozen
user story’s. Contactmomenten zijn de tijden die wij hebben afgesproken op HvA. Ook hebben wij met elkaar afgesproken 
dat we individueel thuis ook verder werken aan de uitgekozen user story(’s) tot deze af is, dit doet eenieder op zijn 
eigen tempo.

**Afspraken communicatie:** Transparantie in communicatie is voor ons heel erg belangrijk, zo belangrijk dat we elkaar 
niet alleen op school tijdens de contactmomenten willen spreken over de voortgang van ons project. Maar wij willen ook 
tussendoor thuis elkaar op de hoogte willen houden over hoe het gaat en verloopt, daarom hebben wij een Whatsapp groep 
waar wij elkaar kunnen contacteren over van alles betreft het project.

**Afspraken aanwezigheid:** Er is samen afgesproken dat wij zoveel mogelijk op contact momenten aanwezig zijn, natuurlijk 
is dat niet altijd even goed mogelijk door verschillende omstandigheden. Wij hebben besproken dat we daar dan ook begrip 
voor moeten hebben en ook gewoon eerlijk en transparant daarin moeten zijn op belangrijke (toets) momenten verwachten 
wij elkaar wel zeker op de campus.

**Afspraken documenten delen**: Om overzichtelijk en netjes te werk te gaan hebben wij met elkaar afgesproken om in 
verschillende Branches te werk te gaan ieder werkt in een zelf aangemaakte Branche en als wij vervolgens documenten van 
elkaar nodig hebben commiten en pushen wij de code/files om zo daar gebruik van te kunnen maken.

**Afspraken Documentatie:**
Om de documentatie eentonig te houden en op een lijn. Spreken wij af dat alle benodigde documentatie, en reviews in 
engelse voertaal worden behandeld.

**Afspraken frameworks:**
Backend:
    • Java   
    • Springboot  

Frontend
    • Typescript  
    • HTML  
    • CSS  
    • Vue  

**Afspraken branches:**

- Per US word er een eigen branch (feature branch) aangemaakt. De branches hanteren de volgende 'naming-convention':
  `US ISSUE NUMBER`-`GITLAB ID`-`shortFeatureDescriptionInCamelCase`. Dus bijvoorbeeld "2-Sowidjj-sortingParty"
- Feature branches worden altijd naar DEV gemerged. Hievoor word DEV eerst naar de feature branch gemerged, mogelijke conflicten opgelost, en vervolgens word er een merge request aangemaakt.
- Merge conflicten *moeten* door iemand anders goedgekeurd zijn, voordat je deze daadwerkelijk naar DEV wordt gemerged.
    - Opties Squash & Delete word aangevinkt bij het mergen
- Bij problemen op dev word er gereset naar de laatst werkende commit. LET OP: Maak eerst een nieuwe branch aan op basis van dev voor t fixen van de bugs. Als dit niet gebeurt kan werk worden verloren.
- Elke vrijdag word de DEV branch naar MAIN gepusht en de SEMVER (meer hierover in Afspraken Changelog) van main geupdate.


**Afspraken Changelog:**

Om bij te houden wat ieder teamlid doet en wat de staat van het product is word er gebruik gemaakt van een changelog. 
Dit gebeurt in het CHANGELOG.md bestand in de root van het project. Dit bestand houd je bij, bij het maken van veranderen, 
en moet dus ook worden gemerged. Hieronder word meer uitleg gegeven over de standaarden die worden gehanteerd. Een korte 
samenvatting:

## 0.0.1 - 2024-10-07

### Added
- Add `getAllParties()` method (sowidjj)

#### Changed
- Refactor `sort()` to improve performance (sowidjj)

