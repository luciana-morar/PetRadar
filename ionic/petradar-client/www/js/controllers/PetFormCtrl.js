angular.module('starter.controllers')
  .controller('PetFormCtrl', function($scope, $stateParams, PetRepository, PhotoService, MapService) {
    $scope.isEdit = $stateParams.id !== 'new';
    $scope.pet = {status: 'pierdut'};

    if ($scope.isEdit) {
      PetRepository.get($stateParams.id).then(function (pet) {
        $scope.pet = angular.copy(pet);
      });
    }

    // dupa salvare ne intoarcem de unde am venit: lista la adaugare, detaliul la editare
    $scope.save = function () {
      if (!$scope.pet.name) {
        return;
      }
      $scope.saving = true;
      ($scope.isEdit ? PetRepository.update($stateParams.id, $scope.pet) : PetRepository.create($scope.pet))
        .then($scope.leave)
        .finally(function () {
          $scope.saving = false;
        });
    };

    // face poza (doar o afișează; salvarea și upload-ul sunt pe butoane)
    $scope.takePhoto = function () {
      PhotoService.take().then(function (photo) {
        $scope.pet.photo = photo;
        $scope.pet.photoFile = null;
        $scope.pet.photoUrl = null;
      }, function () { /* utilizatorul a renunțat */ });
    };

    $scope.saveOnDevice = function () {
      var name = 'pet-' + ($scope.pet.name || 'poza') + '-' + Date.now();
      PhotoService.saveToDevice($scope.pet.photo, name).then(function (where) {
        $scope.pet.photoFile = where;
        $scope.$emit('toast', 'Poză salvată: ' + where);
      }, function () {
        $scope.$emit('toast', 'Nu am putut salva poza pe dispozitiv');
      });
    };

    $scope.uploadPhoto = function () {
      PhotoService.upload($scope.pet.photo).then(function (url) {
        $scope.pet.photoUrl = url;
        $scope.$emit('toast', 'Poză încărcată pe server');
      }, function () {
        $scope.$emit('toast', 'Nu s-a putut încărca (offline sau eroare de server)');
      });
    };

    $scope.pickPhoto = function () {
      PhotoService.pick().then(function (photo) {
        $scope.pet.photo = photo;
        $scope.pet.photoFile = null;
        $scope.pet.photoUrl = null;
      }, function () { /* utilizatorul a renunțat */ });
    };

    $scope.removePhoto = function () {
      $scope.pet.photo = null;
      $scope.pet.photoFile = null;
      $scope.pet.photoUrl = null;
    };

    $scope.pickOnMap = function () {
      MapService.open({lat: $scope.pet.lat, lng: $scope.pet.lng, editable: true})
        .then(function (p) {
          $scope.pet.lat = p.lat;
          $scope.pet.lng = p.lng;
          if (!$scope.pet.location) {
            $scope.pet.location = p.lat.toFixed(4) + ', ' + p.lng.toFixed(4);
          }
        });
    };
  });
