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
| `getAllRoomsReturnsAllSavedRooms()` | AI | Failade: Förväntade sig 2 rum, men hittade 3 rum. |
| `createRoomReturns201Created()` | AI | Behåll. Kontrollerar att API:et skapar ett rum med HTTP 201 och returnerar namn, maxantal och rumskod. |
| `createRoomReturns400WhenRoomNameIsBlank()` | AI | Behåll. Kontrollerar att API:ets validering avvisar ett tomt rumsnamn med HTTP 400. |
| `getAllRoomsReturns200OK()` | AI | Failade: Förväntade sig att det första rummet skulle heta `Test Room`, men fick `Test Room 2 with Postgres`. |
| `getRoomByCodeReturns404WhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att API:et returnerar HTTP 404 när rumskoden saknas. |
| `joinRoomReturnsSavedPlayerWhenRoomExists()` | AI | Behåll. Kontrollerar att spelaren sparas och returneras när rummet finns. |
| `joinRoomSavesNicknameAndRoomAssociation()` | AI | Behåll. Kontrollerar att sparad spelare får rätt nickname och kopplas till rätt rum. |
| `joinRoomThrowsWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att försök att gå med i ett rum som saknas ger HTTP 404 NOT_FOUND. |
| `joinRoomDoesNotSavePlayerWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att ingen spelare sparas när rummet inte hittas. |
| `joinRoomAllowsEighthPlayer()` | AI | Behåll. Kontrollerar att spelare nummer åtta tillåts när sju spelare redan finns i rummet. |
| `joinRoomRejectsNinthPlayerWhenRoomIsFull()` | AI | Behåll. Kontrollerar att spelare nummer nio får HTTP 409 och inte sparas när rummet redan har åtta spelare. |
| `joinRoomReturns201Created()` | AI | Behåll. Kontrollerar att HTTP-anropet låter spelaren gå med och returnerar HTTP 201 med spelarens nickname och rum. |
| `joinRoomReturns400WhenNicknameIsBlank()` | AI | Behåll. Kontrollerar att ett blankt nickname avvisas med HTTP 400. |
| `joinRoomReturns404WhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att anslutning till ett rum som saknas avvisas med HTTP 404. |
| `joinRoomReturns409WhenRoomIsFull()` | AI | Behåll. Kontrollerar att anslutning till ett fullt rum avvisas med HTTP 409. |
| `getPlayersByRoomCodeReturnsPlayers()` | AI | Behåll. Kontrollerar att GET-endpointen returnerar HTTP 200 och rätt spelare för rumskoden. |
| `startGameSavesGameWithRoomAndInitialValues()` | AI | Behåll. Kontrollerar att ett Game sparas med rätt Room och startvärden. |
| `startGameThrowsWhenRoomDoesNotExist()` | AI | Behåll. Kontrollerar att spelstart avvisas när rumskoden inte finns. |
| `startGameCreatesAndSavesActiveGamePlayersForEveryRoomPlayer()` | AI | Behåll. Kontrollerar att varje spelare får en GamePlayer kopplad till rätt Game och Player, med startpoäng 0 och status `ACTIVE`. |
| `startGameSavesGameWithoutGamePlayersWhenRoomHasNoPlayers()` | AI | Behåll. Kontrollerar att ett tomt rum ändå får ett sparat Game men inga GamePlayer-poster. |
| `startGameReturns201CreatedAndPassesRoomCodeToService()` | AI | Behåll. Kontrollerar att spelstart-endpointen returnerar HTTP 201 och skickar rätt rumskod till tjänsten. |
| `getGameReturnsGameDetailsAndPassesGameIdToService()` | AI | Behåll. Kontrollerar att endpointen returnerar HTTP 200 med rätt spelinformation och skickar rätt spel-ID till tjänsten. |
| `getGameResultsReturnsParticipationAndScoreAndPassesGameIdToService()` | AI | Behåll. Kontrollerar att resultat-endpointen returnerar HTTP 200 med spelarens deltagande och poäng samt skickar rätt spel-ID till tjänsten. |
| `getAllQuestionsReturnsAllQuestionsFromRepository()` | AI | Behåll. Kontrollerar att alla frågor från repositoryt returneras och att `findAll()` anropas. |
| `getQuestionByIdReturnsQuestionWhenItExists()` | AI | Behåll. Kontrollerar att frågan med rätt ID returneras från repositoryt. |
| `getQuestionByIdThrowsWhenQuestionDoesNotExist()` | AI | Behåll. Kontrollerar att ett `RuntimeException` kastas när frågan inte finns. |
| `createQuestionSavesAndReturnsQuestion()` | AI | Behåll. Kontrollerar att frågan skickas till repositoryt för att sparas och att det sparade objektet returneras. |
| `getAnswersByQuestionIdReturnsAnswersForQuestion()` | AI | Behåll. Kontrollerar att rätt lista med svar returneras och att repositoryt anropas med rätt questionId. |
| `createAnswerSavesAnswerWithTextAndQuestionWhenQuestionExists()` | AI | Behåll. Kontrollerar att ett svar skapas med rätt text och frågerelation, sparas och returneras. |
| `createAnswerThrowsAndDoesNotSaveWhenQuestionDoesNotExist()` | AI | Behåll. Kontrollerar att ett `RuntimeException` kastas när frågan saknas och att svaret inte sparas. |
| `createQuestionReturns400WhenQuestionTextIsBlank()` | AI | Behåll. Kontrollerar att tom frågetext ger HTTP 400 och att tjänsten inte anropas. |
| `createQuestionReturns400WhenCategoryIsBlank()` | AI | Behåll. Kontrollerar att tom kategori ger HTTP 400 och att tjänsten inte anropas. |
| `getAnswersByQuestionIdReturns200AndAnswerList()` | AI | Behåll. Kontrollerar att endpointen returnerar HTTP 200 med en JSON-array av svar och skickar rätt questionId till tjänsten. |
| `createAnswerReturns201AndCreatedAnswer()` | AI | Behåll. Kontrollerar att endpointen returnerar HTTP 201 med skapat svar och skickar rätt AnswerRequest och questionId till tjänsten. |
| `createAnswerReturns400WhenAnswerTextIsBlank()` | AI | Behåll. Kontrollerar att tom answerText ger HTTP 400 och att tjänsten inte anropas. |
| `createAnswerReturns400WhenAnswerTextContainsOnlyWhitespace()` | AI | Behåll. Kontrollerar att answerText med enbart blanksteg ger HTTP 400 och att tjänsten inte anropas. |
| `submitAnswerReturns200AndCorrectResultWhenAnswerIsCorrect()` | AI | Behåll. Kontrollerar att ett rätt svar ger HTTP 200 med `correct=true`, facitsvar och utdelade poäng. |
| `submitAnswerReturns200AndIncorrectResultWhenAnswerIsWrong()` | AI | Behåll. Kontrollerar att ett felaktigt svar ger HTTP 200 med `correct=false` och noll poäng. |
| `submitAnswerReturns400WhenAnswerTextIsEmpty()` | AI | Behåll. Kontrollerar att tom answerText vid svarsinlämning ger HTTP 400 och att tjänsten inte anropas. |
| `submitAnswerReturns400WhenAnswerTextContainsOnlyWhitespace()` | AI | Behåll. Kontrollerar att answerText med enbart blanksteg vid svarsinlämning ger HTTP 400 och att tjänsten inte anropas. |
| `calculatePopularityIndexCombinesSeoAndWikiWeights()` | AI | Behåll. Kontrollerar att SEO-index 80 och Wiki-index 40 ger popularitetsindex 68. |
| `calculatePopularityIndexThrowsWhenSeoIndexIsAbove100()` | AI | Behåll. Kontrollerar att SEO-index över 100 ger `IllegalArgumentException`. |
| `calculatePopularityIndexThrowsWhenWikiIndexIsNegative()` | AI | Behåll. Kontrollerar att negativt Wiki-index ger `IllegalArgumentException`. |
| `calculateScoreReturns100PointsForPopularityIndex100()` | AI | Behåll. Kontrollerar att popularitetsindex 100 ger 100 poäng. |
| `calculateScoreReturns200PointsForPopularityIndex80()` | AI | Behåll. Kontrollerar att popularitetsindex 80 ger 200 poäng. |
| `calculateScoreReturns300PointsForPopularityIndex60()` | AI | Behåll. Kontrollerar att popularitetsindex 60 ger 300 poäng. |
| `calculateScoreReturns500PointsForPopularityIndex20()` | AI | Behåll. Kontrollerar att popularitetsindex 20 ger 500 poäng. |
| `calculateScoreReturns600PointsForPopularityIndex0()` | AI | Behåll. Kontrollerar att popularitetsindex 0 ger 600 poäng. |
| `calculateScoreThrowsWhenPopularityIndexIsAbove100()` | AI | Behåll. Kontrollerar att popularitetsindex över 100 ger `IllegalArgumentException`. |
| `checkAnswerReturnsCorrectResultAndAwardsCalculatedPoints()` | AI | Behåll. Kontrollerar att rätt svar ger ett korrekt resultat med godkänt svar och poäng beräknade via `RarityService`. |
| `checkAnswerReturnsIncorrectResultWhenAnswerDoesNotMatch()` | AI | Behåll. Kontrollerar att ett felaktigt svar ger `correct=false`, inget facitsvar och noll poäng utan att poängtjänsten anropas. |
| `checkAnswerDoesNotMatchWhenPlayerAnswerIsEmpty()` | AI | Behåll. Kontrollerar att ett tomt spelar-svar inte matchar ett tomt godkänt svar och inte ger poäng. |
| `checkAnswerDoesNotMatchWhenPlayerAnswerNormalizesToEmpty()` | AI | Behåll. Kontrollerar att ett svar som blir tomt efter normalisering inte matchar ett tomt normaliserat facitsvar. |
| `checkAnswerMatchesEvenWhenPlayerUsesDifferentCapitalization()` | AI | Behåll. Kontrollerar att svar med annan versalisering matchar och ger poäng. |
| `checkAnswerThrowsWhenQuestionDoesNotExist()` | AI | Behåll. Kontrollerar att svarskontrollen kastar `RuntimeException` när frågan saknas. |
| `getCurrentQuestionReturnsQuestionAtCurrentQuestionNumber()` | AI | Behåll. Kontrollerar att `Game` returnerar frågan på rätt plats när currentQuestionNumber är 2. |
| `getCurrentQuestionThrowsWhenQuestionsAreNull()` | AI | Behåll. Kontrollerar att `Game` kastar `IllegalStateException` när frågelistan är null. |
| `getCurrentQuestionThrowsWhenCurrentQuestionNumberIsLessThanOne()` | AI | Behåll. Kontrollerar att `Game` kastar `IllegalStateException` när frågenumret är mindre än 1. |
| `getCurrentQuestionThrowsWhenCurrentQuestionNumberExceedsQuestionCount()` | AI | Behåll. Kontrollerar att `Game` kastar `IllegalStateException` när frågenumret överstiger antalet frågor. |
| `nextQuestionIncrementsCurrentQuestionNumber()` | AI | Behåll. Kontrollerar att nästa fråga ökar currentQuestionNumber från 1 till 2. |
| `nextQuestionIncrementsToLastQuestion()` | AI | Behåll. Kontrollerar att frågenumret ökar från 9 till den sista frågan, nummer 10. |
| `nextQuestionFinishesGameWhenOnLastQuestion()` | AI | Behåll. Kontrollerar att spelet får status `FINISHED` på sista frågan och att frågenumret stannar på 10. |
| `nextQuestionIncrementsQuestionNumber()` | AI | Behåll. Kontrollerar att `GameService` går vidare från fråga 1 till fråga 2. |
| `nextQuestionResetsPlayerAnswers()` | AI | Behåll. Kontrollerar att svarstatus återställs för spelarna när spelet går vidare till nästa fråga och att deltagarna sparas. |
| `nextQuestionFinishesGame()` | AI | Behåll. Kontrollerar att spelet avslutas på sista frågan, frågenumret stannar kvar och spelardeltaganden inte återställs. |
| `nextQuestionThrowsWhenGameDoesNotExist()` | AI | Behåll. Kontrollerar att `RuntimeException` kastas när matchen inte finns. |
| `checkGameTimersFetchesActiveGamesFromRepository()` | AI | Behåll. Kontrollerar att timer-tjänsten hämtar spel med status `ACTIVE` från repositoryt. |
| `checkGameTimersAdvancesGameWhenQuestionTimeIsUp()` | AI | Behåll. Kontrollerar att `GameService.nextQuestion()` anropas när frågetiden har gått ut. |
| `checkGameTimersDoesNotAdvanceGameWhenQuestionTimeIsNotUp()` | AI | Behåll. Kontrollerar att nästa fråga inte startas innan frågetiden har gått ut. |
| `checkGameTimersAdvancesOnlyExpiredGamesWhenSeveralAreActive()` | AI | Behåll. Kontrollerar att endast det aktiva spelet vars frågetid gått ut går vidare när flera aktiva spel behandlas. |
| `checkGameTimersDoesNotProcessGamesWhenThereAreNoActiveGames()` | AI | Behåll. Kontrollerar att inga spel behandlas eller avanceras när repositoryt inte returnerar några aktiva spel. |
| `sendPlayerJoinedSendsMessageToRoomDestination()` | AI | Behåll. Kontrollerar att `sendPlayerJoined()` skickar rätt `PlayerJoinedMessage` till `/topic/room/{roomCode}`. |
| `sendPlayerJoinedUsesDifferentDestinationForEachRoomCode()` | AI | Behåll. Kontrollerar att olika rumskoder skickar meddelanden till respektive rumstoppic. |
| `importEuropeanCountryQuestionCallsServiceAndReturnsImportSummary()` | AI | Behåll. Kontrollerar att import-endpointen anropar QuestionBankService och returnerar importsammanfattningen. |
| `importEuropeanCountryQuestionSavesQuestionAndAnswersWithRelativeIndexes()` | AI | Behåll. Kontrollerar att frågan och svar med relativa sidvisningsindex sparas och kopplas korrekt. |
| `importEuropeanCountryQuestionReturnsExistingQuestionWithoutExternalCalls()` | AI | Behåll. Kontrollerar att en befintlig fråga återanvänds utan nya anrop till externa källor eller nya sparningar. |
| `importEuropeanCountryQuestionDoesNotSaveAnythingWhenNoPageviewDataExists()` | AI | Behåll. Kontrollerar att importen avbryts utan att spara när inga svar har sidvisningsdata. |
| `getTotalPageviewsUsesEnglishWikipediaAndSumsTheRequestedDailyPeriod()` | AI | Behåll. Kontrollerar att sidvisningsanropet använder engelska Wikipedia och summerar dagliga värden för den begärda perioden. |
| `getTotalPageviewsReturnsEmptyWhenWikipediaHasNoPageviewData()` | AI | Behåll. Kontrollerar att tom sidvisningsdata hanteras som saknad data utan att skapa ett värde. |
| `getTotalPageviewsTreatsMissingWikipediaArticleAsUnavailable()` | AI | Behåll. Kontrollerar att en saknad Wikipedia-artikel behandlas som otillgänglig data. |
| `calculatePopularityIndexFromPageviewsReturns100ForMostViewedAnswer()` | AI | Behåll. Kontrollerar att det mest visade svaret får popularitetsindex 100. |
| `calculatePopularityIndexFromPageviewsScalesOtherAnswersRelativeToMostViewed()` | AI | Behåll. Kontrollerar att andra svar får ett index proportionellt mot det mest visade svaret. |
| `calculatePopularityIndexFromPageviewsReturnsZeroWhenAllCountsAreZero()` | AI | Behåll. Kontrollerar att noll sidvisningar ger index 0 när jämförelsegruppen också har noll sidvisningar. |
| `calculatePopularityIndexFromPageviewsRejectsCountsAboveMaximum()` | AI | Behåll. Kontrollerar att sidvisningar som överstiger jämförelsegruppens maxvärde avvisas. |
