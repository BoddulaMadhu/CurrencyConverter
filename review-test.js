// Apply a discount expressed as a percentage
function calculateDiscount(price, percentage) {
    return price * (1 - percentage);
}

console.log(calculateDiscount(100, 20));
