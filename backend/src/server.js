require("dotenv").config();

const express = require("express");
const helmet = require("helmet");
const { searchProducts } = require("./providers/flipkart");

const app = express();

app.use(helmet());
app.use(express.json({ limit: "100kb" }));

app.get("/api/health", (req, res) => {
    res.status(200).json({
        success: true,
        service: "AKVIKA API",
        status: "operational",
        timestamp: new Date().toISOString()
    });
});


app.get("/api/products/search", async (req, res) => {
    const query = String(req.query.query || "").trim();

    if (!query || query.length > 120) {
        return res.status(400).json({
            success: false,
            message: "Provide a search query between 1 and 120 characters."
        });
    }

    const requestedLimit = Number.parseInt(req.query.limit || "10", 10);

    if (!Number.isInteger(requestedLimit) || requestedLimit < 1 || requestedLimit > 10) {
        return res.status(400).json({
            success: false,
            message: "Limit must be a number between 1 and 10."
        });
    }

    try {
        const result = await searchProducts(query, requestedLimit);

        return res.status(200).json({
            success: true,
            ...result
        });
    } catch (error) {
        if (error.code === "PROVIDER_NOT_CONFIGURED") {
            return res.status(503).json({
                success: false,
                code: "PROVIDER_NOT_CONFIGURED",
                message: "Flipkart search is unavailable until affiliate API credentials are configured."
            });
        }

        console.error("Flipkart search failed:", error.message);

        return res.status(502).json({
            success: false,
            code: "PROVIDER_REQUEST_FAILED",
            message: "The Flipkart product search could not be completed."
        });
    }
});
if (require.main === module) {
    const PORT = process.env.PORT || 3000;
    app.listen(PORT, "0.0.0.0", () => {
        console.log(`AKVIKA API running on port ${PORT}`);
    });
}

module.exports = app;
