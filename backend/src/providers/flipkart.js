const BASE_URL = "https://affiliate-api.flipkart.net/affiliate/1.0/search.json";

async function searchProducts(query, resultCount = 10) {
    const affiliateId = process.env.FLIPKART_AFFILIATE_ID;
    const affiliateToken = process.env.FLIPKART_AFFILIATE_TOKEN;

    if (!affiliateId || !affiliateToken) {
        const error = new Error("Flipkart Affiliate API credentials are not configured.");
        error.code = "PROVIDER_NOT_CONFIGURED";
        throw error;
    }

    const url = new URL(BASE_URL);
    url.searchParams.set("query", query);
    url.searchParams.set("resultCount", String(resultCount));

    const response = await fetch(url, {
        headers: {
            "Fk-Affiliate-Id": affiliateId,
            "Fk-Affiliate-Token": affiliateToken,
            "Accept": "application/json"
        },
        signal: AbortSignal.timeout(15000)
    });

    if (!response.ok) {
        const error = new Error(`Flipkart API returned HTTP ${response.status}.`);
        error.code = "PROVIDER_REQUEST_FAILED";
        throw error;
    }

    const data = await response.json();

    const products = (data.productInfoList || []).map((item) => {
        const product = item.productBaseInfoV1 || {};
        const shipping = item.productShippingInfoV1 || {};

        return {
            retailer: "Flipkart",
            productId: product.productId || null,
            title: product.title || "Unknown product",
            brand: product.productBrand || null,
            price: product.flipkartSpecialPrice?.amount ??
                product.flipkartSellingPrice?.amount ??
                product.sellingPrice?.amount ?? null,
            currency: product.flipkartSpecialPrice?.currency ??
                product.flipkartSellingPrice?.currency ??
                product.sellingPrice?.currency ?? "INR",
            mrp: product.maximumRetailPrice?.amount ?? null,
            imageUrl: product.imageUrls?.["400x400"] ||
                product.imageUrls?.["200x200"] || null,
            productUrl: product.productUrl || null,
            inStock: product.inStock ?? null,
            seller: shipping.sellerName || null,
            source: "flipkart_affiliate_api"
        };
    });

    return {
        retailer: "Flipkart",
        query,
        fetchedAt: new Date().toISOString(),
        products
    };
}

module.exports = { searchProducts };
