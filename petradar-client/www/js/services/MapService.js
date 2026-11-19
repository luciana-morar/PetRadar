angular.module('starter.services')
  .factory('MapService', function($ionicModal, $rootScope, $q, $timeout, $ionicPopup) {
    var CLUJ = { lat: 46.7712, lng: 23.6236 };    // unde se centrează harta dacă nu avem punct

    // opts: { lat, lng, editable } -> promise cu {lat, lng} când apeși "Gata"
    function open(opts) {
      var d = $q.defer();
      var scope = $rootScope.$new();
      var map, marker;

      scope.editable = !!opts.editable;
      scope.chosen = (opts.lat != null && opts.lng != null) ? { lat: opts.lat, lng: opts.lng } : null;

      function setPoint(p) {                        // pune / mută markerul
        scope.chosen = p;
        if (marker) { marker.setLatLng(p); } else { marker = L.marker(p).addTo(map); }
      }

      function build() {
        var start = scope.chosen || CLUJ;
        map = L.map('pet-map').setView([start.lat, start.lng], scope.chosen ? 16 : 13);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
          { attribution: '© OpenStreetMap' }).addTo(map);
        if (scope.chosen) { setPoint(scope.chosen); }
        if (scope.editable) {
          map.on('click', function(e) {
            scope.$apply(function() { setPoint({ lat: e.latlng.lat, lng: e.latlng.lng }); });
          });
        }
      }

      scope.useMyLocation = function() {            // GPS
        navigator.geolocation.getCurrentPosition(function(pos) {
          scope.$apply(function() {
            var p = { lat: pos.coords.latitude, lng: pos.coords.longitude };
            setPoint(p);
            map.setView([p.lat, p.lng], 16);
          });
        }, function() {
          $ionicPopup.alert({ title: 'Locație', template: 'Nu am putut afla locația. Verifică permisiunea.' });
        }, { enableHighAccuracy: true, timeout: 10000 });
      };

      function close() { if (map) { map.remove(); } scope.modal.remove(); }
      scope.confirm = function() { var p = scope.chosen; close(); d.resolve(p); };
      scope.cancel = function() { close(); d.reject(); };

      $ionicModal.fromTemplateUrl('templates/map-modal.html', { scope: scope, animation: 'zoom-in' })
        .then(function(modal) {
          scope.modal = modal;
          modal.show();
          $timeout(build, 350);                     // așteptăm să apară modalul, ca harta să aibă dimensiune
        });

      return d.promise;
    }

    return { open: open };
  })
