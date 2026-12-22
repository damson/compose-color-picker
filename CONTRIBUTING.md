# Contributing

Pull requests are welcome. You do not need to ask first.

## The one command

```
./gradlew check apiCheck koverVerify :color-picker:koverVerify :color-picker:verifyRoborazziDebug
```

That is everything CI runs, under a JDK 21. If it passes locally it passes there.

The two `koverVerify` tasks are two different gates, which is why both are named: the root one holds
`HsvColor` and `ThumbTrack` at 100% of lines and branches, and the module one holds the library
overall at 90% of lines and 65% of branches.

**`verifyRoborazziDebug` is the screenshot check, and `check` does not run it.** Under a plain test
run the screenshot tests pass without comparing anything, so CI also reads Roborazzi's summary and
fails a run that compared zero images. After a deliberate visual change, record the goldens again
with `./gradlew :color-picker:recordRoborazziDebug` and commit the images with the change.

**JDK 21 is required**, not optional. Robolectric loads the Android jar for the emulated SDK, and
the API 36 jar refuses to load under anything earlier. On JDK 17 every test fails in setup with
`Failed to create a Robolectric sandbox`, which reads like broken tests rather than a wrong JDK.

## Style

```
./gradlew formatKotlin
```

ktlint and detekt run inside `check`, and the command above fixes most of what ktlint reports.
[`docs/kotlin-style.md`](docs/kotlin-style.md) says where the rules live, which brace rules review
enforces, and how to install an optional pre-commit hook that checks what you stage.

`color`, never `colour`: in code, KDoc, docs and the strings the previews and tests use, to match
the API it describes. The one exception is the sample app's British copy, which overrides the
strings that differ in `sample/src/main/res/values-en-rGB/strings.xml`; a new sample string with
the word in it gets its line there too.

## Branches and pull requests

**One long-lived branch, `main`.** Cut a short-lived branch from it, open a pull
request back into it, and delete the branch on merge. `feature/<what-it-does>` and
`fix/<what-it-fixes>` are the prefixes in use; nothing enforces the naming.

**A release is a tag on `main`, not a branch.** There is no integration branch to
promote from, which is deliberate: a release run reads the workflow present at the
ref the event carries, so a tag cut on a branch work never lands on can publish a
release that attaches nothing with no check going red. One branch makes that
impossible rather than guarded against.

**A backport is cut on demand.** If a released version ever needs a patch after
`main` has moved on, branch `release/<x.y>` from that version's tag, fix it there,
and tag from it. Nothing maintains such a branch between releases.

Three templates, and the two uncommon ones have to be named in the URL because
GitHub applies the default without offering a choice:

| Flow | Base | Template |
|---|---|---|
| Ordinary work | `main` | the default, applied automatically |
| The version bump before a tag | `main` | add `?template=version-bump.md` to the compare URL |
| Backport on a `release/<x.y>` branch | that branch | add `?template=hotfix.md` |

## What a change needs

- **A test that has been seen failing.** Break what your new test guards, watch it go red, put it
  back. A check that has never failed is not known to check anything, and a picker's bugs are
  mostly silent: a thumb clipped at its track's end or a sheet seated over a hinge looks like a
  layout choice.
- **A public declaration documented where a caller could not work it out.** Units, coordinate space,
  what a value is packed as, what a name misleads about. Not a restatement of the signature.
- **`./gradlew apiDump` run and the result committed** if you changed the public API. `apiCheck`
  fails the build otherwise, which is the point: an accidental break should cost us a red build
  rather than costing a consumer a broken one.
- **The README's animation stitched again** whenever the goldens are recorded again:
  `python3 docs/media/make-adaptive-animation.py`. The gallery shows the goldens themselves, but the
  animation is a copy, and nothing fails when it goes stale.

## Testing windows you do not have

The arrangement is chosen from the window the picker is given, so the tests set the window with a
Robolectric qualifier (`@Config(qualifiers = "w891dp-h411dp-land")`) and pass a fold in directly
through the internal `ColorPickerDialog` overload. Add to those rather than reaching for a device: a
test that needs a particular foldable only ever runs on one desk.

A test that reads pixels needs `@GraphicsMode(NATIVE)`. Without it every `Canvas` call is a no-op
and the test passes against an empty image. `ColorPickerDialogTestBase` carries it, so a test that
extends it cannot leave it out.

## Scope

A color picker whose pieces work on their own: the field, the sliders, the track geometry, the color
type, and a sheet that seats them in whatever window it gets. Color maths that a picker needs
(harmonies, contrast against a background) belongs here; a general color-science library does not.

## Cutting a release

**One pull request, then one tag.** Nothing else is manual.

1. Open an ordinary pull request against `main` that sets `VERSION_NAME` in
   `gradle.properties` and dates the `CHANGELOG.md` heading for that version.
   Both modules read `VERSION_NAME`, so it is the only place a version is
   declared.
2. Merge it, then push the tag on the resulting commit:
   `git tag 0.3.0 && git push origin refs/tags/0.3.0`.

That is the whole procedure. The tag push runs two workflows, and both create
what they publish rather than reacting to something a person made.

**The tag carries no `v`.** JitPack's coordinate *is* the tag, so `v0.3.0` is
served as version `v0.3.0` while every file says `0.3.0`.

**The tag cannot be moved or deleted.** A ruleset blocks both on anything
matching `[0-9]*`, because a moved tag serves different bytes under one
coordinate to anyone whose build service caches per tag, and JitPack does.
`non_fast_forward` alone does not stop a move: the rule that does is `update`.
The admin role bypasses, so a genuinely mis-cut tag can still be corrected
deliberately.

**A tag that disagrees with `VERSION_NAME` is refused by both workflows, before
either publishes anything.** `release.yml` also stops if `CHANGELOG.md` has no
section for the version, because the release notes are built from it. Both happen before the
release object exists, so the only thing to undo is the tag.

**Publishing the API reference rests on two repository settings** that no
workflow can set for itself. Both are set; they are recorded here because
nothing in the build fails if one is undone, and a fork starts with neither.
Pages is enabled with "GitHub Actions" as its source, and the `github-pages`
environment carries a `tag: *` deployment rule beside the default-branch one,
because the run's ref is a tag and GitHub creates that environment limited to
the default branch. Without the rule the deploy is refused with a message
naming a branch for a tag. A manual run of `docs.yml` from a branch proves the
setup without cutting a release.

Two of the five attached files come with caveats worth knowing before anyone
relies on them.

- **The aar is for reading and archiving. JitPack is how you depend on this.** The aar's own
  coordinates are `com.devddagnet:color-picker`, which resolves nowhere, and JitPack serves
  `com.github.damson:compose-color-picker`. The pom and the Gradle metadata are attached beside it,
  so a consumer who does drop it into `libs/` can at least see the Compose and activity dependencies
  it needs.
- **The sample apk is debug-signed, and every release's is signed by a different key.** The runner
  generates one when none exists, so consecutive samples cannot upgrade over each other: uninstall the
  previous one first. Its `versionCode` is 1 and stays there, which would block an upgrade on its own
  even if the keys matched. It is also debuggable and unminified, which is fine for reading and is not a
  release build of anything.
