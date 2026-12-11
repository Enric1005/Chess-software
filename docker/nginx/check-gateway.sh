#!/bin/sh
set -u

api="${API_URL:-http://localhost:8080/api}"
root="${api%/api}"
stamp="$(date +%s)"
username="prueba_$stamp"
password="clave-de-prueba-$stamp"
failures=0

field() {
    sed -n "s/.*\"$1\":\"\([^\"]*\)\".*/\1/p"
}

status() {
    curl -s -o /dev/null -w '%{http_code}' "$@"
}

expect() {
    description="$1"
    expected="$2"
    actual="$3"
    if [ "$actual" = "$expected" ]; then
        echo "correcto  $description ($actual)"
    else
        echo "FALLA     $description: se esperaba $expected y llegó $actual"
        failures=$((failures + 1))
    fi
}

guest="$(curl -s -X POST "$api/guests")"
guestToken="$(echo "$guest" | field token)"
guestPlayer="$(echo "$guest" | field playerId)"
expect "entrar como invitado sin token" "true" "$([ -n "$guestToken" ] && echo true || echo false)"

registration="{\"firstName\":\"Prueba\",\"lastName\":\"Puerta\",\"birthDate\":\"2000-01-01\",\"email\":\"$username@ejemplo.com\",\"username\":\"$username\",\"password\":\"$password\",\"role\":\"SPECTATOR\"}"
expect "registrarse sin token" "201" "$(status -X POST -H 'Content-Type: application/json' -d "$registration" "$api/accounts")"
spectator="$(curl -s -X POST -H 'Content-Type: application/json' -d "{\"login\":\"$username\",\"password\":\"$password\"}" "$api/sessions")"
spectatorToken="$(echo "$spectator" | field token)"
spectatorAccount="$(echo "$spectator" | field accountId)"
expect "entrar con la cuenta sin token" "true" "$([ -n "$spectatorToken" ] && echo true || echo false)"

expect "ruta protegida sin token" "401" "$(status "$api/games?status=WAITING")"
expect "ruta protegida con token falso" "401" "$(status -H 'Authorization: Bearer token-falso' "$api/games?status=WAITING")"
expect "estadísticas sin token" "401" "$(status "$api/stats/players/$guestPlayer")"
expect "ruta protegida con token válido" "200" "$(status -H "Authorization: Bearer $guestToken" "$api/games?status=WAITING")"

room="$(curl -s -X POST -H "Authorization: Bearer $guestToken" -H 'X-Player-Id: jugador-falso' "$api/games?minutes=5")"
roomId="$(echo "$room" | field id)"
expect "el jugador sale del token aunque el cliente mande otro" "$guestPlayer" "$(echo "$room" | field whitePlayerId)"
expect "cerrar la sala de prueba" "200" "$(status -X POST -H "Authorization: Bearer $guestToken" "$api/games/$roomId/abandon")"

expect "espectador leyendo" "200" "$(status -H "Authorization: Bearer $spectatorToken" "$api/games?status=WAITING")"
expect "espectador creando una sala" "403" "$(status -X POST -H "Authorization: Bearer $spectatorToken" "$api/games?minutes=5")"

expect "crear jugadores desde fuera" "404" "$(status -X POST -H "Authorization: Bearer $guestToken" "$api/players")"
expect "desvincular jugadores desde fuera" "404" "$(status -X POST -H "Authorization: Bearer $guestToken" "$api/players/$guestPlayer/unlink")"
expect "consultar sesiones desde fuera" "404" "$(status -H "Authorization: Bearer $guestToken" "$api/sessions/$guestToken")"
expect "archivar partidas desde fuera" "404" "$(status -X POST -H "Authorization: Bearer $guestToken" "$api/matches")"
expect "comprobar credenciales desde fuera" "404" "$(status -X POST -H "Authorization: Bearer $guestToken" "$api/credentials")"
expect "comprobar tokens desde fuera" "404" "$(status -H "Authorization: Bearer $guestToken" "$api/verify")"
expect "ruta que no existe" "404" "$(status -H "Authorization: Bearer $guestToken" "$api/nada")"
expect "rutas internas desde fuera" "404" "$(status "$root/internal/game-service/health")"

expect "borrar la cuenta de prueba" "204" "$(status -X DELETE -H "Authorization: Bearer $spectatorToken" "$api/accounts/$spectatorAccount")"
expect "cerrar la sesión del espectador" "204" "$(status -X DELETE -H "Authorization: Bearer $spectatorToken" "$api/sessions/$spectatorToken")"
expect "cerrar la sesión del invitado" "204" "$(status -X DELETE -H "Authorization: Bearer $guestToken" "$api/sessions/$guestToken")"
expect "un token cerrado ya no vale" "401" "$(status -H "Authorization: Bearer $guestToken" "$api/games?status=WAITING")"

if [ "$failures" -gt 0 ]; then
    echo "$failures comprobaciones fallidas"
    exit 1
fi
echo "Todas las comprobaciones correctas"
