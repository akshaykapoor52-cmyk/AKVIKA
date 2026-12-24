const { test } = require("node:test");
const assert = require("node:assert/strict");
const app = require("../src/server");

const server = app.listen(0, "127.0.0.1");

test("API endpoints", async (t) => {
    const address = server.address();
    const baseUrl = `http://127.0.0.1:${address.port}`;

    await t.test("Health endpoint returns 200", async () => {
        const response = await fetch(`${baseUrl}/api/health`);
        const data = await response.json();

        assert.equal(response.status, 200);
        assert.equal(data.success, true);
        assert.equal(data.service, "AKVIKA API");
    });

    await t.test("Empty search query returns 400", async () => {
        const response = await fetch(`${baseUrl}/api/products/search?query=`);
        const data = await response.json();

        assert.equal(response.status, 400);
        assert.equal(data.success, false);
    });

    await t.test("Invalid result limit returns 400", async () => {
        const response = await fetch(
            `${baseUrl}/api/products/search?query=iphone&limit=20`
        );
        const data = await response.json();

        assert.equal(response.status, 400);
        assert.equal(data.success, false);
    });

    await t.test("Missing Flipkart credentials return 503", async () => {
        const response = await fetch(
            `${baseUrl}/api/products/search?query=iphone`
        );
        const data = await response.json();

        assert.equal(response.status, 503);
        assert.equal(data.code, "PROVIDER_NOT_CONFIGURED");
    });
});

test("Close test server", async () => {
    await new Promise((resolve, reject) => {
        server.close((error) => error ? reject(error) : resolve());
    });
});
