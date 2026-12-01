angular.module('starter.services')
  .constant('API', {
    // la dezvoltare (ionic serve, port 8100) API-ul e pe 3000; altfel e chiar adresa de unde s-a încărcat pagina
    url: location.port === '8100' ? 'http://localhost:3000' : location.origin
  });
