# Third-party notices

Movie Ku is MIT licensed (see [LICENSE](LICENSE)). It bundles the third-party material below, which
keeps its own license. Data and images shown in the app are not bundled: they are fetched at runtime
from the TMDB API.

## Bundled assets

### TMDB metadata and images

The app displays movie and TV metadata, posters and backdrops supplied by
[The Movie Database (TMDB)](https://www.themoviedb.org/).

> This product uses the TMDB API but is not endorsed or certified by TMDB.

Nothing from TMDB is stored in this repository; the API key is supplied by whoever builds the app.

### Comfortaa font

`app/src/main/res/font/comfortaa_regular.ttf`, `comfortaa_bold.ttf`, `comfortaa_light.ttf`

- Copyright 2008 The Comfortaa Project Authors (<https://github.com/googlefonts/comfortaa>)
- Licensed under the **SIL Open Font License, Version 1.1**.
- Full license text: <https://openfontlicense.org/open-font-license-official-text/>

The OFL permits bundling and redistribution with an application, including a commercial one, as long
as the font files are not sold on their own and this notice is retained. The files here are
unmodified.

### Material Design icons

The vector drawables under `app/src/main/res/drawable/` that follow the Material Design icon set
(`ic_arrow_back_black_24dp`, `ic_arrow_back_white_24dp`, `ic_favorite_white_24dp`,
`ic_favourite_gray_24dp`, `ic_favourite_red_24dp`, `ic_language`, `ic_movie_filter_white_24dp`,
`ic_refresh_grey_24dp`, `ic_search_gray`, `ic_settings_white_24dp`, `ic_broken_image`) are derived
from Google's Material Design Icons.

- Copyright Google LLC
- Licensed under the **Apache License, Version 2.0**
  (<http://www.apache.org/licenses/LICENSE-2.0>).

### Project assets with no third-party notice

`ic_movie_active_512.png`, `ic_movie_active.xml`, `ic_movie_inactive.xml`, `ic_tv_active.xml`,
`ic_tv_inactive.xml`, `dot_default.xml`, `dot_selected.xml`, `ic_launcher_background.xml`, and the
screenshots `splash.png`, `movie.png`, `tv.png`, `detail.png`, `search.png`, `favorite.png`.

No third-party license text accompanies these files in this repository; they were made for the
original app. If you believe one of them is derived from a licensed icon set, open an issue and it
will be attributed or replaced. Until then they are covered by the repository's own MIT license.

## Runtime dependencies

Third-party libraries are declared in `app/build.gradle` and resolved from Google Maven, Maven Central
and JitPack (BlurView). Their licenses are those of their upstream projects: AndroidX, Material
Components, Compose, Room, Lifecycle, Retrofit, OkHttp, Gson, Glide, Coil, Firebase, Chucker and
BlurView are Apache-2.0, with the notices travelling inside the artifacts.

## Vendored source

### Image-loading painters — `app/src/main/java/com/anangkur/movieku/utils/imageloading/`,
`utils/coil/`, `utils/BlurTransformation.kt`

Adapted for Coil 2 from the Coil sample project
(<https://github.com/coil-kt/coil/tree/main/samples/compose>) and from Coil's own painter
implementations.

- Copyright 2019 Coil Contributors
- Licensed under the **Apache License, Version 2.0**
  (<http://www.apache.org/licenses/LICENSE-2.0>).

Class and package names were changed when the code was adapted; the Apache-2.0 terms are unchanged.
