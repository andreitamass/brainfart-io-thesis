# AI-Report

## 1. Tools and Rules
Im using Codex OpenAI in Intelji as AI agent and ChatGPT. Codex will be used for generating code and unit tests.
ChatGPT will be used as a tutor thru out the project to explain code and unit tests. I will review every code before accepting
implementation by agent.

I will also use the instructions in CODEX.md to guide the AI agents work

## 2. Testlista

| Testfall | Källa | Motivering |
|---|---|---|
| `createRoomAlwaysSetsMaximumPlayersToEight()` | AI | Behåll. Kontrollerar att nya rum alltid får plats för högst åtta spelare. |
| `createRoomSetsInitialStatusToWaiting()` | AI | Behåll. Kontrollerar att ett nytt rum får statusen `WAITING`. |
| `createRoomSetsRoomName()` | AI | Behåll. Kontrollerar att rummets namn sparas korrekt. |
| `createRoomGeneratesSixCharacterCode()` | AI | Behåll. Kontrollerar att rumskoden har sex tecken från den tillåtna teckenuppsättningen. |
| `createRoomGeneratesUniqueCodes()` | AI | Behåll. Kontrollerar att två nya rum får olika rumskoder. |
| `createRoomTrimsRoomName()` | AI | Behåll. Kontrollerar att inledande och avslutande blanksteg tas bort från rumsnamnet. |
| `findRoomByCodeReturnsRoom()` | AI | Behåll. Kontrollerar att ett rum hittas med sin rumskod. |
| `findRoomByCodeReturnsEmptyWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att sökning efter en okänd rumskod ger ett tomt `Optional`. |
| `getAllRoomsReturnsAllSavedRooms()` | AI | Behåll. Kontrollerar att alla rum som testet sparat returneras. |
| `createRoomReturns201Created()` | AI | Behåll. Kontrollerar att API:et skapar ett rum med HTTP 201 och returnerar namn, maxantal och rumskod. |
| `createRoomReturns400WhenRoomNameIsBlank()` | AI | Behåll. Kontrollerar att API:ets validering avvisar ett tomt rumsnamn med HTTP 400. |
| `getAllRoomsReturns200OK()` | AI | Behåll. Kontrollerar att API:et returnerar HTTP 200 och en JSON-lista med ett skapat rum. |
| `getRoomByCodeReturns404WhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att API:et returnerar HTTP 404 när rumskoden saknas. |
| `joinRoomReturnsSavedPlayerWhenRoomExists()` | AI | Behåll. Kontrollerar att spelaren sparas och returneras när rummet finns. |
| `joinRoomSavesNicknameAndRoomAssociation()` | AI | Behåll. Kontrollerar att sparad spelare får rätt nickname och kopplas till rätt rum. |
| `joinRoomThrowsWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att försök att gå med i ett rum som saknas ger HTTP 404 NOT_FOUND. |
| `joinRoomDoesNotSavePlayerWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att ingen spelare sparas när rummet inte hittas. |
| `joinRoomAllowsEighthPlayer()` | AI | Behåll. Kontrollerar att spelare nummer åtta tillåts när sju spelare redan finns i rummet. |
| `joinRoomRejectsNinthPlayerWhenRoomIsFull()` | AI | Behåll. Kontrollerar att spelare nummer nio får HTTP 409 och inte sparas när rummet redan har åtta spelare. |
