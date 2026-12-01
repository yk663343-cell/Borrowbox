function searchItems() {
    let searchText = document.getElementById("searchInput").value.toLowerCase();
    let cards = document.querySelectorAll(".card");

    cards.forEach(function(card) {
        let itemName = card.querySelector("h3").textContent.toLowerCase();

        if (itemName.includes(searchText)) {
            card.style.display = "block";
        } else {
            card.style.display = "none";
        }
    });
}

function borrowItem(itemName) {
    alert("Borrow request selected for: " + itemName);
}