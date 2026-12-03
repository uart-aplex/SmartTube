# Pointer And Keyboard Input

## Scope

Local input fixes on top of 32.74. The retired Mixes sidebar remains removed;
Mix playback, Member, clock/weather, startup and quiet HTTP logging patches remain.

The upstream BaseGridView on master, inspected on 2026-11-15, has the same
pre-existing touch/key dispatch implementation as the local 32.74 baseline:
https://github.com/yuliskov/SmartTube/blob/d5ec59296325e6d609a8c67dcd3bd3af34822138/leanback-1.0.0/src/main/java/androidx/leanback/widget/BaseGridView.java

Upstream already attempts touch compatibility by changing focus-scroll strategy.
The local changes below extend this existing behavior; this was not introduced
by the Mixes sidebar work. Device-specific symptoms still require real testing.

## Behavior

- Primary mouse sequences in Leanback grids use copied touchscreen-source events
  only inside RecyclerView interception and scrolling. Cards still receive the
  original mouse events. Secondary-button events are unchanged. Injected mouse
  events with no button state are also supported.
- Video-card mouse clicks are handled on release. A stationary hold opens the
  existing menu on release; moving beyond Android touch slop or cancellation
  suppresses both clicks and menus. Holding first does not prevent later dragging.
- Finger and remote long presses keep their existing behavior.
- Direction-key down in touch mode restores focus to the current/selected grid
  item before normal Leanback navigation. Touch-capable devices use
  `FOCUS_SCROLL_ITEM`: focus moves within the visible list and only scrolls at an
  edge. TV-only devices retain aligned scrolling. After pointer scrolling goes
  idle, an offscreen focus is moved to a visible item using the non-aligned mode.
- Touch-capable video cards have a cyan focus outline, including when title text
  is hidden. Their drawable state explicitly retains focus/selection because
  upstream BaseCardView filters these states out of its foreground.

## Builds And Validation

- Validation includes existing common tests and pointer/card/grid regression tests.
- Stable package: `org.smarttube.stable`, original local debug certificate.
- Parallel test flavor: `stinputtest`, package `org.smarttube.inputtest`, displayed
  as `SmartTube Input Test`; dependency variants fall back to `ststable`.
- Build with `:smarttubetv:assembleStinputtestDebug` for parallel installation.
- X4000 USB installation succeeded. Its existing stable 32.71 has a different
  certificate, so it was not removed or replaced. Test-app data is independent.
- X4000 direction keys moved selection and scrolled the list in the first test.
  A first drag test exposed source conversion reaching child cards; normalization
  was moved to RecyclerView's own touch handlers and a real-grid test was added.

## CX-1 Hardware Finding

On 2026-11-15 the user's physical arrow controls still paged despite the app-side
fixes. LeanbackActivity received ADB-injected DPAD events, but no corresponding
DPAD events from the physical controls. A focused `getevent` capture on CX-1's
touch interface (`/dev/input/event17` on this connection) showed `BTN_TOUCH DOWN`,
successive decreasing `ABS_Y` values, and `BTN_TOUCH UP` when the user tested the
down control. The hardware path was sending a swipe, not a keyboard arrow.

The user confirmed this is a Bluetooth-direct air-mouse remote. Turning its mouse
mode off did not stop the digitizer swipes. No system input mapping was changed.

`Cx1SwipeNavigation` adapts only CX-1-named non-mouse pointer input in
BrowseActivity. It consumes the entire remote pointer sequence, without touching
the remote's arbitrary screen coordinate, and emits one DPAD down/up pair on release.
Upward swipes mean DPAD_DOWN, matching content-scroll direction; other axes follow
the same convention. Stationary taps (including small jitter) emit DPAD_CENTER to
activate the focused item. Cancelled sequences emit no key.
Ordinary phone touchscreen input, mouse-source input (including CX-1 air mouse),
and real keyboard keys are not translated. This narrowly scoped rule is based on
the captured hardware gesture, not a general heuristic for phone touches. Sidebar
headers are focusable in touch mode so the digitizer transition does not clear
their focus before the synthetic OK key arrives.

Final local validation: 66 tests passed (38 common, 28 app input tests). Stable
and parallel-test APK builds succeeded. The latest parallel test APK was installed
on X4000; stable 32.71 remains untouched. A visible cyan card outline was confirmed
on-device. The user confirmed the CX-1-specific build works with the physical
remote: down/right now move the card focus rather than paging the list.

The follow-up OK fix translates CX-1 stationary digitizer taps to DPAD_CENTER
instead of forwarding fixed screen coordinates. Sidebar focus survives touch-mode
entry. A real header-fragment regression test verifies remote OK invokes the
focused header even when the remote tap coordinates lie elsewhere. This follow-up
build was installed on X4000 and the user confirmed physical OK works.

On touch-capable devices, the sidebar now handles UP/DOWN by adjacent adapter
position rather than searching only among currently visible views. An already
visible target receives focus without paging; an offscreen target is explicitly
scrolled/materialized before focus is handed over. OK and horizontal navigation
are not intercepted. Three additional header tests cover moving up after scrolling,
reaching the first item, and leaving OK/horizontal keys untouched. The sidebar
The first scroll follow-up did not resolve the user's case. The revised path uses
the actually focused adapter position when available and immediately lays out
offscreen targets rather than relying on the previous smooth scroller. The header
grid reserves its alignment offset as top padding, clipped to keep rows out of the
title/search overlay. Tests now use IconHeaderItemPresenter/PageRow and assert
that target bounds lie inside this padded viewport, matching the production UI.
X4000 screenshots confirmed all six configured sections and Home below the title
area. The user confirmed the revised build works with the physical CX-1: upper
sidebar sections are reachable and no longer hidden behind the title/search area.
