(function () {
  var MAX = 5;
  var conteneur = document.getElementById('passagers');
  var totalEl = document.getElementById('total');
  var nbEl = document.getElementById('nb');
  var bouton = document.getElementById('btn-confirmer');
  var prix = parseFloat(document.getElementById('plan').dataset.prix);
  var saisies = {};

  function formater(n) { return n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ' ') + ' FCFA'; }

  function rafraichir() {
    var coches = Array.prototype.slice.call(document.querySelectorAll('.seat-input:checked'));
    coches.forEach(function (c) {
      var champ = document.getElementById('nom_' + c.value);
      if (champ) saisies[c.value] = champ.value;
    });
    conteneur.innerHTML = '';
    coches.forEach(function (c) {
      var div = document.createElement('div');
      div.className = 'mb-2';
      div.innerHTML = '<label class="form-label small mb-1">Passager — siège <strong>' + c.value + '</strong></label>' +
        '<input type="text" class="form-control" required maxlength="80" placeholder="Nom complet" ' +
        'id="nom_' + c.value + '" name="nom_' + c.value + '">';
      conteneur.appendChild(div);
      div.querySelector('input').value = saisies[c.value] || '';
    });
    nbEl.textContent = coches.length;
    totalEl.textContent = formater(prix * coches.length);
    bouton.disabled = coches.length === 0;
  }

  document.querySelectorAll('.seat-input').forEach(function (c) {
    c.addEventListener('change', function () {
      if (document.querySelectorAll('.seat-input:checked').length > MAX) {
        c.checked = false;
        alert('Vous pouvez réserver au maximum ' + MAX + ' places.');
      }
      rafraichir();
    });
  });
  rafraichir();
})();
