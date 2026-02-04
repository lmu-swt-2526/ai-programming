# Intro KI-gestützte Softwareentwicklung

1. Spec-driven Development
2. Rulefiles
3. Plan Mode und Sandbox
4. MCP Servers
5. Skills and Hooks

## Spec-driven Development

1. Die KI hat einen beschränkten Kontext:  
  ![](context-window.png)

    - Ab ~50% gefülltem Kontext führt Context-Degradation zu stark abnehmender Qualität.
    - Konsequenzen:
        - Wir müssen das **notwendige** Wissen in den Kontext bekommen. (z.B. über direkte `@dir/file`-Referenzen)
        - Wir müssen Gedächtnis **extern speichern** (in Dateien) und KI
          helfen, das notwendige Wissen zu finden.
2. Häufige Iterationen über Code füllen Kontext schnell,
   wenig erfolgversprechend.
   - Konsequenzen:
        - Sinnvoll, Code in **einem** Durchgang richtig zu generieren (one-shot)
        - Dafür muss KI genau wissen, was sie tun soll.
3. Neue Sicherheitsrisiken durch KI: [Prompt Injection](https://genai.owasp.org/llmrisk/llm01-prompt-injection/) bei Download von Informationen aus dem Internet.
    ![](web-fetches.png)
    - Konsequenzen:
        - Downloads von Web-Informationen prüfen
        - Pläne nutzen, vor der Umsetzung kritisch prüfen
4. KI produziert manchmal schlechten oder fehlerhaften Code.
   Je seltener das passiert, desto leichtsinniger werden wir!
    - Konsequenzen:
        - Wir sollten der KI Möglichkeiten geben, den Code **deterministisch** zu prüfen (statische Analysen, Tests)
        - Wir müssen Code **selbst** prüfen (Code Reviews, manuelle Tests)

Eine Entwicklung der agilen Softwareentwicklung
war, Code als die einzige Quelle der Wahrheit zu betrachten.
Spezifikationen und Entwürfe waren Dokumente die nach
der ursprünglichen Planung schnell veralteten und weggeworfen
wurden. "Eine falsche Dokumentation ist schlimmer als gar keine."

**Aber jetzt**: Lassen wir Code von der KI generieren, verschiebt sich der Fokus weg von Code hin zu Spezifikationen und Entwürfen,
die dokumentieren, was der Code tun soll (höheres Abstraktionsniveau).

**Empfohlenes Vorgehen:**

1. Viel Zeit in Planning Mode investieren, um einen
   klaren und guten Plan zu erstellen.
2. Plan als Spezifikation persistieren, damit spätere Code-Generierungen darauf zugreifen können.
4. KI anweisen, konkrete deterministische Prüfungen durchzuführen.
5. KI-Anweisungen und Spezifikationen im Git tracken.

Im folgenden unterschiedliche Techniken, um das zu unterstützen.  

**Siehe auch todo:cast #137: Topic: Spec-Driven-Development ([Apple Podcasts](https://podcasts.apple.com/de/podcast/137-topic-spec-driven-development/id1467179396?i=1000734986288), [YouTube](https://www.youtube.com/watch?v=8oI4DLl5_zc), [Spotify](https://open.spotify.com/episode/4oD6uyWpcMjkAiSJJGsNak?si=S6SLV7AiQkOAOjvn3SlkCA))**

**Siehe auch [Claude Code's Best Practices](https://code.claude.com/docs/en/best-practices).**

## Rulefiles

- Dateien, die in jedes Prompt der KI integriert werden.
- Allgemeines Wissen über erwartetes Verhalten und Projekt.
- Unterschiedliche Level: Globale Rulefile, Projekt-spezifische Rulefile, Agenten-spezifische Rulefile
- Kann mithilfe der KI generiert werden!
  Beispiel in [.claude/skills/init-rulefile/SKILL.md](/.claude/skills/init-rulefile/SKILL.md) (auch mit KI generiert 😉)

- **Verwendung projekt-spezifisches Rulefile**:
    - Allgemeiner Kontext für das Projekt:
      ```md
      ## Project Overview
      
      MensaApp is a client-server Java desktop application for university cafeteria management. See `plans/0-Requirements.md` for personas and user stories, and `plans/1-Architektur.md` for architecture decisions. Both files should be maintained continuously.
      ```
    - Wichtigste Befehle:
      ```md
      ## Build Commands
      
      Git commands require sandbox bypass (`dangerouslyDisableSandbox: true`).
      
      ./gradlew build          # Build the project
      ./gradlew test           # Run all tests
      ./gradlew test --tests "FullyQualifiedClassName"  # Run single test class
      ./gradlew test --tests "ClassName.methodName"     # Run single test method
      ./gradlew run            # Run the application
      ./gradlew check          # Run all checks including linting
      ```
    - Projektstruktur definieren:
      ```md
      ## Project Structure

      plans/                    # Feature plans and requirements
      plans/0-Requirements.md   # Personas and user stories
      plans/1-Architektur.md    # Architecture decisions
      plans/ADRs/               # Architecture Decision Records
      ```
    - Erwartetes Vorgehen, Software-Architektur, etc.
      ```md
      ## Incremental Development

      Implement features in small, incremental steps where each step provides useful functionality:
      
      1. **Start with domain model** - entities and value objects first
      2. **Add business logic** - services that operate on domain objects
      3. **Simple output first** - console or minimal UI before complex GUI
      4. **Defer infrastructure** - add network, persistence, complex UI later
      5. **Each step must work** - no "scaffolding" that requires future steps
      
      Do not build infrastructure (JSON serialization, network protocols) until the core domain logic works standalone.

      ### Code Quality

      - Use clear names that match domain terminology
      - Use package structure and visibility to disambiguate, not verbose class names
      - Prefer immutable data structures for domain objects without mutable state
      - Add classes/records freely to model the domain correctly
      - Respect Law of Demeter: distinguish between data structures and behavior-rich classes
      - Use dependency injection to decouple unrelated concepts
      ```

Vollständiges Beispiel in [/CLAUDE.md](/CLAUDE.md).

Rulefile hat unterschiedlichen Namen, je nach Tool:

- Claude Code: [`CLAUDE.md`](https://code.claude.com/docs/en/memory)
- GitHub Copilot: [`.github/copilot-instructions.md`](https://docs.github.com/en/copilot/how-tos/configure-custom-instructions/add-repository-instructions)
- Cursor: [Markdown-Dateien in `.cursor/rules/`](https://cursor.com/docs/context/rules)

Von https://code.claude.com/docs/en/best-practices#write-an-effective-claude-md:
```quote
CLAUDE.md is loaded every session, so only include things that apply broadly. For domain knowledge or workflows that are only relevant sometimes, use skills instead. Claude loads them on demand without bloating every conversation.

Keep it concise. For each line, ask: “Would removing this cause Claude to make mistakes?” If not, cut it. Bloated CLAUDE.md files cause Claude to ignore your actual instructions!
```

## Plan Mode und Sandbox

- Plan Mode aktivieren, um Pläne zu erzeugen.
- Hier häufig iterieren, bis Plan gut ist.
- KI anweisen, eigenen Plan auf Konsistenz zu prüfen:
  ```md
  Review your plan critically. Check consistency and make sure
  that all statements are unambiguous. Are there any gaps in the plan?
  If anything is unclear, ask me about clarification.
  ```

- Falls verfügbar: Sandbox ([Claude Code](https://code.claude.com/docs/en/sandboxing), [Cursor](https://cursor.com/docs/agent/terminal#sandbox)) nutzen,
  um Zugriff auf lokale Daten auf aktuelles Projekt zu beschränken (kein `rm -rf /` möglich).

## MCP

- MCP: "Managed Claude Processors" - dedizierte KI-Instanzen für spezifische Aufgaben.
- Weit unterstützter Standard

- Idee: Spezifische MCP-_Server_ (läuft lokal!) für wiederkehrende Aufgaben erstellen,
  die dann in verschiedenen Projekten genutzt werden können.
  KI erhält Zugriff auf MCP-Server und kann Anfragen schicken.

- Beispiel eines MCP-Servers in Python:
  ```python
  mcp = FastMCP("Greeting Server")

  @mcp.tool()
  def greet(
      name: str = Field(description="Name of the person to greet"),
      language: str = Field(
          description="Language for the greeting (en or de)",
          default="en",
      ),
  ) -> str:
      """Generate a personalized greeting in the given language."""
      greetings = {"en": "Hello", "de": "Hallo"}
      prefix = greetings.get(language, greetings["en"])
      return f"{prefix}, {name}!"
  ```
- MCP-Server müssen zur jeweiligen KI-Konfig hinzugefügt werden.

## Skills and Hooks

- Skills können bei Bedarf ausgeführt werden (quasi gespeicherte Prompts)
- Hooks ([GitHub Copilot](https://docs.github.com/en/copilot/how-tos/use-copilot-agents/coding-agent/use-hooks), [Claude Code](https://code.claude.com/docs/en/hooks-guide)) sind Befehle, die deterministisch zu bestimmten Ereignissen ausgeführt werden.  
  Beispiel:
  ```quote
  Add a strict checkstyle config and google-java-format, and create a Claude Code hook that always runs checkstyle (through gradle) when a task is finished.
  ```
  Produziert:
  ```json
    "hooks": {
    "Stop": [
      {
        "matcher": "",
        "hooks": [
          {
            "type": "command",
            "command": "./gradlew checkstyleMain checkstyleTest"
          }
        ]
      }
    ]
  }
  ```