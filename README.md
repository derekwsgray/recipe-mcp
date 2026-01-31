# Paprika3 MCP Server

An MCP (Model Context Protocol) server that enables LLMs to add, browse, and search recipes in a Paprika Recipe Manager account. Users can ask an AI to "Add this recipe to my Paprika account" or "What Chicken recipes do I have?" from a webpage, text, or conversation.

## Features

### Adding recipes
- **add_recipe**: Add a structured recipe (name, ingredients, directions, etc.) directly to Paprika
- **parse_and_add_recipe**: Parse raw recipe text or fetch from a URL, extract structured data using AI, then add to Paprika

### Browsing and searching
- **list_categories**: List all recipe categories/tags (e.g. Dinner, Chicken, Desserts)
- **list_recipes**: List all recipes with names and UIDs
- **get_recipe**: Fetch a full recipe by UID (ingredients, directions, metadata)
- **search_recipes**: Search by recipe name (partial match) or category/tag (e.g. "Chicken", "Dinner")

## Requirements

- Java 21+
- Paprika account credentials
- OpenAI API key (optional; required only for `parse_and_add_recipe`; without it, the server starts and `add_recipe` works, but `parse_and_add_recipe` returns a helpful error)

## Quick Start (Downloaded JAR)

If you downloaded the JAR (e.g. from a release):

1. **Create a folder** and put these files in it:
   - `paprika3-mcp-server-0.0.1-SNAPSHOT.jar`
   - `run-paprika-mcp.sh`
   - `.env` (create from `.env.example`)

2. **Create `.env`** with your credentials:
   ```
   PAPRIKA_EMAIL=your-email@example.com
   PAPRIKA_PASSWORD=your-password
   OPENAI_API_KEY=sk-your-openai-key
   ```

3. **Make the script executable:**
   ```bash
   chmod +x run-paprika-mcp.sh
   ```

4. **Configure Claude Desktop** — edit `~/.config/Claude/claude_desktop_config.json`:
   ```json
   {
     "mcpServers": {
       "paprika": {
         "command": "/full/path/to/run-paprika-mcp.sh"
       }
     }
   }
   ```

5. **Restart Claude Desktop**

## Configuration

Copy `.env.example` to `.env` and fill in your values. `bootRun` automatically loads `.env`:

```bash
cp .env.example .env
# edit .env with your credentials
./gradlew bootRun
```

| Variable | Description |
|----------|-------------|
| `PAPRIKA_EMAIL` | Your Paprika account email |
| `PAPRIKA_PASSWORD` | Your Paprika account password |
| `OPENAI_API_KEY` | OpenAI API key (optional; enables AI-powered `parse_and_add_recipe`) |

## Building from Source

```bash
./gradlew build
```

The JAR is output to `build/libs/paprika3-mcp-server-0.0.1-SNAPSHOT.jar`. Copy `run-paprika-mcp.sh` and `.env.example` into that directory for distribution.

## Running (Developers)

`bootRun` automatically loads `.env`:

```bash
cp .env.example .env
# edit .env with your credentials
./gradlew bootRun
```

Or run the JAR with the wrapper script (loads `.env` automatically). Stderr is redirected to `paprika-mcp-server.log` so MCP stdout stays clean:

```bash
./run-paprika-mcp.sh
```

## Testing

```bash
./gradlew test
```

## Project Structure

- `PaprikaClient` - REST client for Paprika sync API (Basic auth, recipe upload, GET recipes/categories)
- `RecipeTools` - MCP tools: add_recipe, parse_and_add_recipe, list_categories, list_recipes, get_recipe, search_recipes
- `RecipeParseService` - Uses Spring AI to extract structured recipe from text
- `RecipeMapper` - Maps between internal models and Paprika API format

## Credits

This project relies on excellent reverse-engineering work from the Paprika community:

- **[paprika-api.md](https://gist.github.com/mattdsteele/7386ec363badfdeaad05a418b9a1f30a)** by [Matt Steele](https://gist.github.com/mattdsteele) — Documents the Paprika sync API (Basic auth, `POST /sync/recipe/{uid}/` with multipart gzipped JSON), recipe format, and endpoint patterns. Essential reference for implementing recipe upload.

- **[Kappari](https://github.com/johnwbyrd/kappari)** by [John Byrd](https://github.com/johnwbyrd) — Comprehensive reverse-engineering of Paprika 3's API and SQLite database. Includes detailed documentation on authentication, endpoints, encoding, schema, and crypto. Used to validate our v1 sync implementation and understand v2 API differences.
