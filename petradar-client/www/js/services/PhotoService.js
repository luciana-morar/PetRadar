angular.module('starter.services')

  .factory('PhotoService', function($q, $http, API) {
    var MAX = 600;   // latura maximă în pixeli

    // micșorează o poză (dataURL) și o returnează tot ca dataURL
    function shrink(dataUrl) {
      var d = $q.defer();
      var img = new Image();
      img.onload = function() {
        var scale = Math.min(1, MAX / Math.max(img.width, img.height));
        var canvas = document.createElement('canvas');
        canvas.width = Math.round(img.width * scale);
        canvas.height = Math.round(img.height * scale);
        canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height);
        d.resolve(canvas.toDataURL('image/jpeg', 0.6));
      };
      img.onerror = function() { d.reject('imagine invalidă'); };
      img.src = dataUrl;
      return d.promise;
    }

    // face o poză -> promise cu "data:image/jpeg;base64,..."
    function take() {
      var d = $q.defer();

      if (window.cordova && navigator.camera) {            // pe telefon
        navigator.camera.getPicture(function(base64) {
          d.resolve('data:image/jpeg;base64,' + base64);
        }, function(msg) { d.reject(msg); }, {
          quality: 60,
          destinationType: Camera.DestinationType.DATA_URL,
          sourceType: Camera.PictureSourceType.CAMERA,
          targetWidth: MAX, targetHeight: MAX,
          correctOrientation: true
        });
        return d.promise;
      }

      var input = document.createElement('input');          // în browser
      input.type = 'file';
      input.accept = 'image/*';
      input.setAttribute('capture', 'environment');
      input.onchange = function() {
        if (!input.files[0]) { return d.reject('anulat'); }
        var reader = new FileReader();
        reader.onload = function() { shrink(reader.result).then(d.resolve, d.reject); };
        reader.readAsDataURL(input.files[0]);
      };
      input.click();
      return d.promise;
    }

    function toBlob(dataUrl) {
      var bytes = atob(dataUrl.split(',')[1]);
      var arr = new Uint8Array(bytes.length);
      for (var i = 0; i < bytes.length; i++) { arr[i] = bytes.charCodeAt(i); }
      return new Blob([arr], { type: 'image/jpeg' });
    }

    // alege o poză existentă din galeria dispozitivului -> promise cu "data:image/jpeg;base64,..."
    function pick() {
      var d = $q.defer();

      if (window.cordova && navigator.camera) {            // aplicație Cordova: galeria telefonului
        navigator.camera.getPicture(function(base64) {
          d.resolve('data:image/jpeg;base64,' + base64);
        }, function(msg) { d.reject(msg); }, {
          quality: 60,
          destinationType: Camera.DestinationType.DATA_URL,
          sourceType: Camera.PictureSourceType.PHOTOLIBRARY,
          targetWidth: MAX, targetHeight: MAX,
          correctOrientation: true
        });
        return d.promise;
      }

      var input = document.createElement('input');          // browser / mobil prin link
      input.type = 'file';
      input.accept = 'image/*';                             // fără "capture": se deschide galeria / fișierele
      input.onchange = function() {
        if (!input.files[0]) { return d.reject('anulat'); }
        var reader = new FileReader();
        reader.onload = function() { shrink(reader.result).then(d.resolve, d.reject); };
        reader.readAsDataURL(input.files[0]);
      };
      input.click();
      return d.promise;
    }

    // descarcă poza ca fișier .jpg (în Descărcări)
    function download(dataUrl, name) {
      var url = URL.createObjectURL(toBlob(dataUrl));
      var a = document.createElement('a');
      a.href = url;
      a.download = name + '.jpg';
      a.style.display = 'none';
      a.setAttribute('data-tap-disabled', 'true');
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      setTimeout(function() { URL.revokeObjectURL(url); }, 10000);
    }

// salvează poza ca fișier pe dispozitiv -> promise cu locul unde a ajuns
    function saveToDevice(dataUrl, name) {
      var d = $q.defer();
      var file = name + '.jpg';

      //  fișier real în memoria aplicației
      if (window.cordova && window.cordova.file && window.resolveLocalFileSystemURL) {
        window.resolveLocalFileSystemURL(cordova.file.dataDirectory, function(dir) {
          dir.getFile(file, { create: true }, function(f) {
            f.createWriter(function(writer) {
              writer.onwriteend = function() { d.resolve(f.toURL()); };
              writer.onerror = d.reject;
              writer.write(toBlob(dataUrl));
            }, d.reject);
          }, d.reject);
        }, d.reject);
        return d.promise;
      }

      // în browser (laptop sau mobil): descărcare în folderul Descărcări
      download(dataUrl, name);
      d.resolve('Descărcări / ' + file);
      return d.promise;
    }

    function upload(dataUrl) {
      return $http.post(API.url + '/api/photos', { dataUrl: dataUrl }, { timeout: 8000 })
        .then(function(r) { return r.data.url; });
    }
    return { take: take, pick: pick, saveToDevice: saveToDevice, download: download, upload: upload };

  })


