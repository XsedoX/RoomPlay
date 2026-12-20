// Aspire TypeScript AppHost
// For more information, see: https://aspire.dev

import { createBuilder } from "./.aspire/modules/aspire.mjs";

const builder = await createBuilder();
const dbUsername = await builder.addParameter("db-username", { secret: false });
const dbPassword = await builder.addParameter("db-password", { secret: true });

const dbServer = await builder
  .addPostgres("database", { userName: dbUsername, password: dbPassword })
  .withHostPort({ port: 5432 });

const postgres = await dbServer.addDatabase("postgres");

const shortLivedCache = await builder.addValkey("short-lived-cache");

var api = await builder
  .addSpringBootApp("api", "../backend-java")
  .withEnvironment("SERVER_PORT", "7654") // Reserved variable has to be SERVER_PORT not PORT (aspire)
  .withEnvironment("DB_HOST", await dbServer.host())
  .withEnvironment("DB_PORT", await dbServer.port())
  .withEnvironment("DB_NAME", "postgres")
  .withEnvironment("DB_USERNAME", dbUsername)
  .withEnvironment("DB_PASSWORD", dbPassword)
  .withEnvironment("REDIS_HOST", await shortLivedCache.host())
  .withEnvironment("REDIS_PORT", await shortLivedCache.port())
  .withEnvironment("REDIS_PASSWORD", await shortLivedCache.passwordParameter())
  .withEnvironment("REDIS_SSL_ENABLED", "false")
  .waitFor(postgres)
  .waitFor(shortLivedCache);

await builder
  .addViteApp("frontend", "../frontend/")
  .withBun()
  .withHttpEndpoint({ port: 5173 })
  .publishAsStaticWebsite({ apiPath: "/api/v1", apiTarget: api })
  .waitFor(api);

await builder.build().run();
