const amountInput = document.getElementById("amount");
const fromCurrency = document.getElementById("fromCurrency");
const toCurrency = document.getElementById("toCurrency");
const convertBtn = document.getElementById("convertBtn");
const swapBtn = document.getElementById("swapBtn");
const resultDiv = document.getElementById("result");
const loadingDiv = document.getElementById("loading");
const errorDiv = document.getElementById("error");

async function loadCurrencies() {
  try {
    const response = await fetch("/api/currencies");
    const currencies = await response.json();

    const options = Object.entries(currencies)
      .map(
        ([code, name]) => `<option value="${code}">${code} - ${name}</option>`
      )
      .join("");

    fromCurrency.innerHTML = options;
    toCurrency.innerHTML = options;

    fromCurrency.value = "USD";
    toCurrency.value = "EUR";
  } catch (error) {
    console.error("Error loading currencies:", error);
  }
}

async function convertCurrency() {
  const amount = amountInput.value;
  const from = fromCurrency.value;
  const to = toCurrency.value;

  if (!amount || amount <= 0) {
    showError("Please enter a valid amount");
    return;
  }

  resultDiv.style.display = "none";
  errorDiv.style.display = "none";
  loadingDiv.style.display = "block";

  try {
    const response = await fetch(
      `/api/convert?from=${from}&to=${to}&amount=${amount}`
    );
    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.error || "Conversion failed");
    }

    displayResult(data);
  } catch (error) {
    showError(error.message);
  } finally {
    loadingDiv.style.display = "none";
  }
}

function displayResult(data) {
  document.getElementById("resultValue").textContent = data.result.toFixed(2);
  document.getElementById("resultCurrency").textContent = data.to;
  document.getElementById("rateFrom").textContent = data.from;
  document.getElementById("rateValue").textContent = data.rate.toFixed(6);
  document.getElementById("rateTo").textContent = data.to;

  const date = new Date(data.timestamp * 1000);
  document.getElementById("timestamp").textContent = date.toLocaleString();

  resultDiv.style.display = "block";
}

function showError(message) {
  document.getElementById("errorMessage").textContent = message;
  errorDiv.style.display = "block";
  loadingDiv.style.display = "none";
  resultDiv.style.display = "none";
}

function swapCurrencies() {
  const temp = fromCurrency.value;
  fromCurrency.value = toCurrency.value;
  toCurrency.value = temp;
}

convertBtn.addEventListener("click", convertCurrency);
swapBtn.addEventListener("click", swapCurrencies);

amountInput.addEventListener("keypress", (e) => {
  if (e.key === "Enter") {
    convertCurrency();
  }
});

loadCurrencies();