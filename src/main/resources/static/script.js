function searchItems() {
    let searchText = document.getElementById("searchInput").value.toLowerCase();
    let cards = document.querySelectorAll(".card");

    cards.forEach(function(card) {
        let itemName = card.querySelector("h3").textContent.toLowerCase();
        let category = card.querySelector(".item-category").textContent.toLowerCase();

        if (itemName.includes(searchText) || category.includes(searchText)) {
            card.style.display = "block";
        } else {
            card.style.display = "none";
        }
    });
}

async function borrowItem(itemName) {
    let borrowerEmail = prompt("Enter your registered email:");

    if (!borrowerEmail) {
        alert("Email is required to send a borrow request.");
        return;
    }

    try {
        const response = await fetch("/api/borrow/request", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                itemName: itemName,
                borrowerEmail: borrowerEmail
            })
        });

        if (!response.ok) {
            throw new Error("Request failed");
        }

        const result = await response.json();

        alert("Borrow request submitted successfully! Status: " + result.status);

    } catch (error) {
        alert("Unable to submit borrow request. Please try again.");
        console.error(error);
    }
}

async function loadItems() {
    const container = document.querySelector(".items-container");

    try {
        const response = await fetch("/api/items");

        if (!response.ok) {
            throw new Error("Unable to fetch items");
        }

        const items = await response.json();

        container.innerHTML = "";

        if (items.length === 0) {
            container.textContent = "No items available yet.";
            return;
        }

        items.forEach(function(item) {
            const card = document.createElement("div");
            card.className = "card";

            const img = document.createElement("img");
            img.src = "https://placehold.co/500x300?text=BorrowBox+Item";
            img.alt = item.itemName;

            const content = document.createElement("div");
            content.className = "card-content";

            const category = document.createElement("div");
            category.className = "item-category";
            category.textContent = item.category;

            const name = document.createElement("h3");
            name.textContent = item.itemName;

            const description = document.createElement("p");
            description.textContent = item.description;

            const bottom = document.createElement("div");
            bottom.className = "item-bottom";

            const price = document.createElement("div");

            const label = document.createElement("small");
            label.textContent = "Rental Price";

            const amount = document.createElement("h4");
            amount.textContent = "₹" + item.price + " / day";

            const button = document.createElement("button");
            button.textContent = "Borrow";
            button.onclick = function() {
                borrowItem(item.itemName);
            };

            price.append(label, amount);
            bottom.append(price, button);
            content.append(category, name, description, bottom);
            card.append(img, content);

            container.appendChild(card);
        });

    } catch (error) {
        container.textContent = "Unable to load items. Please try again.";
        console.error(error);
    }
}

document.addEventListener("DOMContentLoaded", loadItems);