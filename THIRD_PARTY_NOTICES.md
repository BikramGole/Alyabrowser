# Third-party notices

## Lichess chess theme assets

The offline chess board theme uses the Lichess `cburnett` piece set, the Lichess brown board colors, and the Lichess `lisp` sound set downloaded from the Lichess source repository:

- Repository: https://github.com/lichess-org/lila
- Pieces: https://github.com/lichess-org/lila/tree/master/public/piece/cburnett
- Sounds: https://github.com/lichess-org/lila/tree/master/public/sound/lisp
- License: GNU Affero General Public License v3.0 (`LICENSES/AGPL-3.0.txt`)

The piece SVGs are converted to Compose vector path data in `ChessPieces.kt`; the sound effects are included unmodified as Ogg Vorbis files under `app/src/main/res/raw/`. The cburnett piece artwork was created by Colin M.L. Burnett and is distributed by Lichess. All Lichess-derived assets remain under the AGPL-3.0 license.
