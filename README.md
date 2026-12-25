# BattleCraft Server Pack

BattleCraft is a consolidated Minecraft Forge 1.20.1 server-oriented modpack that integrates multiple custom gameplay modules into a unified codebase.

## Technical Specifications

*   **Version** — `2026.12.25v3` in files, `25.12.26v3 PRE-ALPHA` on screen. This is a public test build.
*   **Platform**: Minecraft Forge 1.20.1 (Forge 47.4.22)
*   **Java Version**: Toolchain set to Java 17
*   **Build System**: Gradle

## Interface

HUD panels, buttons and controls share the same rendering code. Text and icons sit above the glass and stay in place as the background bends. Sliders follow the pointer during a drag. A separate spring controls how the thumb grows and turns transparent on contact, including quick taps and changes of direction.

The HUD captures the scene before drawing the first panel. Menus can capture it again after dimming the world or opening another layer. The renderer makes the capture opaque so the glass stays visible against the sky. The lens shifts the sample position along the edge, with a small colour fringe. The direction and distance controls adjust the bend. The distance scales with the width of the edge, which is limited to 26% of the shorter side of the panel.

In **Liquid dimmed**, the centre blurs the scene behind text. The rim blends in up to 64% of the original scene so the bend remains visible on small panels. That contribution fades to zero towards the centre. Both **Clear glass** and **Clear dimmed** keep the scene sharp across the panel. The coordinate label samples the minimap itself. The map and its markers stay in place.

The first-run setup offers three rendering modes. Liquid glass enables the lens, Blur keeps the blurred backdrop and Plain skips the capture. You can change the setting in Customization. The glass design credits ReGlass and RedxAx.

* **Island**: a pill in the top-left corner, above the notifications, which stack under it and follow its height as it grows and shrinks. At rest it carries a square avatar with rounded corners - the cover of whatever is playing, else the player's Discord picture, else the head off their own skin, drawn as a plain square: the head and hat layers are read back off the skin texture once, composed, and re-cut whenever the drawn size changes, at a side that is a whole multiple of eight screen pixels and laid on the physical pixel grid, so every skin pixel keeps the same width and the edges stay straight - their name, and the frame rate and round-trip to the server spelled out as `fps` and `ping` rather than glyphs, both sampled once every twenty ticks rather than every frame, the latency shifting from the text tone through amber to red as it climbs. When audio starts anywhere on the machine the island springs open into a card: artwork, track, artist beneath it, a progress bar and the elapsed and total time set as one line under it. Every word on the island is set in the live ink rather than the dimmed or faint one - artist, times and the FPS and ping units included - because a pill that small sits over the world rather than over a panel, and the quieter inks were read there as a rendering fault rather than a hierarchy. That bar is not driven straight off the reported position: ordinary playback is the clock running, so the position the session reports is checked against the position the clock predicts, and only a disagreement larger than a second is treated as someone having moved the track. When it is, the fill travels to the new place over just under half a second instead of jumping there, and a lit head rides the edge of it while it travels and is gone once it arrives, since a fill crossing a three-minute track is otherwise too small a movement to read. The clock beside it goes straight to the new time, because a number that eases is a number that is wrong for half a second. A change of track resets the bar rather than sending it travelling. After five seconds it folds back to a pill laid out in two rows: the title and a sound visualiser beside it on top - and that visualiser is a real meter rather than a loop. Each of its six bars is a band of the spectrum rather than a share of one number, laid out and tuned against an iPhone playing a test track of tones, stepped noise and a sweep: the bridge opens a loopback capture, keeps the last 2048 samples in a ring, windows them and runs an FFT, and adds up the bins of each band as the iPhone splits them - under 95 Hz, 80 to 188 Hz, up to 560 Hz, up to 1.5 kHz, up to 4.5 kHz and up to 10 kHz - from the bass on the left to the treble on the right. The capture is aimed at the process tree of whatever application the session names, so the bars answer that player and nothing else the machine is doing - a voice in a Discord call, a video in another window, the interface's own clicks - and it follows the player from one application to the next, tearing the old capture down and raising a new one on the tree the session moved to. The root of that tree is found through the process table rather than guessed, because a browser plays its audio out of a child process. Only when no application is known at all does it fall back to the older capture, which takes everything except the game's own process tree, and a machine where neither can open falls back again to a plain device loopback. It reads the application's stream before the system volume control, so the bars stand the same height whether the machine is at full volume or a quarter of it. The player's own volume slider sits inside that stream, though, while the iPhone's curve is fitted to a track at full digital level, so the level is referred back to it: a running level of the loudest band, taken in decibels, scales every read as if the track were playing at full volume. It works like a compressor, catching up with a rise in two seconds and letting go of a fall over eight. A reference that was fast both ways undid the music as well as the slider, lifting a song's fade-out and every quiet passage back to full height within a second, so the bars seemed not to hear them; one that was slow both ways drove a drop into the ceiling. A fade-out to -30 dB now ends at under a third of the height, a quiet opening after a loud track starts at a quarter and grows with it, a riser before a drop visibly climbs, and the drop stands a third taller than the verse without freezing at the top. The price is the slider: turned up, the bars settle in two seconds, turned down hard, they take about ten to stand as tall again. Above 0.6 of the height the bars are eased toward the top rather than cut at it, so a loud passage keeps them moving. There is no ceiling on that gain and no fixed silence floor, because either one hands the height back to the slider as soon as the stream drops to it - Spotify at an ordinary setting arrives some forty decibels under full scale; a read forty-five decibels under the running level counts as a pause and leaves the bars resting instead of blowing up the noise. The height then grows with the band's amplitude to the power of 0.76 over a gate at -54 dB, each band carries the gain the iPhone gives it, and silence is answered by silence; the sensitivity dial moves the whole row up or down from there. A peak meter was tried first and is kept as the fallback for a machine where the capture cannot open: it reports one number per interval, and on a mastered track that number barely moves, which is a visualiser standing still no matter what arithmetic is applied to it. They move the way the iPhone's Dynamic Island moves them, measured frame by frame off screen recordings: the bands are read fifteen times a second, so the row answers in steps instead of trailing the sound through a smoothing filter. The recordings show each bar snapping to the level it was heading for and only then easing toward the new one, which keeps every fresh level a full read behind; here a bar eases from wherever it stands to the fresh level, climbing in 48 ms and settling in 75 ms, which is softer frame to frame than the recorded motion yet still close to the sound, and a sharp rise - a hit - does not wait for the next read at all but moves the grid onto itself. The bridge writes each set of bands from its capture thread the moment a packet of sound arrives, roughly every 10 ms, instead of from the script loop that paused while it asked Windows about sessions, and the bridge alone runs on a one-millisecond timer so that loop is not held to the default 15.6 ms. Against the recorded motion the bars sit about 50 ms closer to the sound, and only a rise sharp enough to count as a hit breaks the fifteen-a-second rhythm. Dials in the customization window scale the whole thing without touching the bands themselves: how far the sound drives the bars, how often they take a new level, how fast they climb, and the lightness and saturation of their colours, each from a quarter to double the default, and the default is the iPhone. The row is painted from the cover rather than in the launcher accent, the way the iPhone paints it: the artwork is shrunk to 32 by 32, blurred with a Gaussian a little over a seventh of its side wide, and the middle three quarters of its width and nearly all of its height are laid over the row, so a red top-left corner comes out as red at the top of the leftmost bar and the colours run across the bars as one soft field. Lightness is pressed into the band the island uses and a dark cover is lifted until its lightest point reaches the same level, and saturation is raised by about a third; every figure is fitted to the bar colours in the recordings. The splatting weight is squared rather than plain bilinear, since a plain one spreads every pixel two cells in each direction - a third of the picture - and a subject on the cover smeared across the whole row instead of sitting where it is. Every bar is a four-stop gradient read off seven rows of that field, anchored to the row rather than to the bar, so the colours stay where they are while the bars move rather than sliding up and down with the sound, and a new cover washes in over less than half a second. Two stops and no more: the fill is a fan of triangles around the middle of the shape, so a stop partway down a side bleeds diagonally inwards, and on something as narrow as a bar a run of stops read as dark crosses laid over the row. Nothing is invented: no palette is generated and no hue is chosen, the pixels are simply averaged where they lie, which is why a black and white cover gives a silver ramp instead of falling back to the theme. A cell's colour and its lightness are taken from two different averages, because one weighting cannot serve both. The colour comes from a mean weighted by each pixel's own saturation, since a sixth of a picture usually holds a bright field and a dark subject and a flat mean of the two is mud rather than either; the lightness comes from the plain mean, because under the saturation weighting anything black counts for almost nothing and never reaches the row at all. The saturation lost to averaging - opposite hues cancel each other where a mean is taken - is given back afterwards, up to the mean saturation of the pixels that went into the cell and no further, so a mostly grey region cannot be dragged into a pure colour by a handful of vivid pixels. The whole row is then raised together by its own brightest cell rather than cell by cell, and the bottom of the range is compressed rather than clipped, so a dark cover stays legible against the glass without losing the difference between its shadows and its blacks. Each cell travels to its new track along an arc of hue rather than straight through grey, so the middle of the change is a colour and not a smear of it. Switching it off returns the bars to the accent. Under that row sit the same clock and a hairline of progress, while the name, frame rate and ping move into a second capsule that opens beside it - fixed at the resting height, so it never grows with the card - the way the real island splits when two things are live at once. A player that publishes no timeline at all - Telegram is one - has its time counted on the island from the moment the track appeared, holding still on pause, and since there is no length to fill, the hairline gives its place to the artist: the row reads the artist and the elapsed time instead of a stalled 0:00 / 0:00. There is no cross-fade between those states and no second avatar: two springs carry the whole layout, one from rest to playing and one from pill to card, and every size and position is read off them, so the picture grows and travels rather than being swapped, and only the one line that changes meaning fades from the name to the title in place. Playback is read from the Windows media session - the same channel every browser and player already reports to - so Chrome and its forks, Firefox and its forks, Edge, Opera, Brave, Yandex, Tor, Zen, Spotify, Yandex Music and the rest are covered without knowing anything about them in particular, and so are the Windows Media Player app, Telegram, AIMP, foobar2000 and MusicBee. A Store app or Telegram names itself in that session by an app id rather than an executable, so the bridge finds the process behind the id - through the package id for a Store app, and through the process name inside the id for the rest - and the bars still listen to that player alone instead of the whole machine. A session carrying no metadata at all, or one whose properties can no longer be read, is passed over rather than chosen: that is what a reloaded tab leaves behind in the list, and taking it emptied the island while the music played on. A browser can also stop publishing the session outright - Firefox drops the media controller when the tab holding it is reloaded and does not raise it again until some new element starts, which on a music site means an advert or a quick run through several tracks - and that would fold the island away with the sound still coming out of the machine. So the bridge falls back to listening: it measures the output of the application that last held a session, or, when there was none, finds the loudest player among the machine's audio sessions, and keeps the island open as a single-row pill carrying the site's name where the title would be, the visualiser beside it, and no artwork, clock or progress, because none of those can be known. It says what it knows and nothing more; the moment Windows reports a session again the card comes back with it. The same listening covers players that never report to Windows at all - VLC, PotPlayer, MPC, Winamp, the old Windows Media Player, Telegram and a handful more - and it takes over from a session that is only paused, so a Spotify or a browser tab left on pause no longer holds the island while a local player is audibly playing. A local player writes the track into its window title, and the pill shows that instead of the player's name: the player's own tag, the playlist number and the file extension are cut off, and a title that is nothing but the player's name is not taken for a track. A new player is heard within about a second and a half of starting. The artwork comes from the same session: a small C# reader ships as source and is compiled on the machine against the metadata Windows already carries, since the scripting host alone cannot open the thumbnail stream, and the result is trimmed of the frame some players wrap around it, squared and masked before it becomes a texture. It lives in one file that each new track overwrites and the game deletes on the way out. Whatever format the player hands over, the bridge re-encodes it to PNG through Windows itself, because the Windows Media Player app and Telegram sometimes give bitmaps the game's decoder rejects; a track with no artwork, or artwork that cannot be read, shows the avatar rather than the cover of the track before it, and a picture the session publishes a moment after the title is still picked up. A change of artwork is a turn rather than a swap. The card pivots about its own vertical axis, to the right when the track moved forward and to the left when it moved back, and because the interface is drawn in an orthographic projection - where a turn one way and a turn the other collapse to the same squeeze - the quad is cut into vertical strips and each is placed at its own depth, so the near half grows, the far half shrinks, and the side it is turning to can be read. Which side that is comes out of a stack of what has already been heard, since Windows never says which button was pressed: the previous track is the one on top of that stack and taking it pops it, anything else pushes the departing track and counts as forward, and a track that ran to its end is always forward, so a two-track playlist does not turn backwards every other time. Two texture slots are kept in rotation for this, because writing the arriving cover over the same address would close a texture still being drawn on the front face. The far side carries that cover mashed: the sample point is dragged through two layers of warped noise and mirrored back into the image rather than clamped to its edge, so the colours of the arriving cover fold into each other instead of streaking off the border, and a short spiral blur is laid over that. The far side is unwrapped in reverse, the way the back of a real card is printed, since past the right angle the strips run right to left and the arriving cover would otherwise be drawn mirrored for the whole second half and snap round at the end. The mash holds while the card opens and then clears on an eased fall that reaches nothing shortly before the turn does, so the card lands sharp instead of snapping out of a blur on the last frame, and the rounding of its corners is computed in the shader rather than read from the baked alpha, which the warp would have crawled outwards along with the colour. A pause folds the island back after three seconds, while a track that has stalled on the network - the position standing still while the session keeps reporting - is given ten, so a hiccup does not throw the player away. On anything that is not Windows the island simply never leaves its resting state.
*   **Hotbar**: replaces the vanilla one. The row sits on one glass tray; empty slots collapse away and the row re-centres itself, so only slots holding an item take up space. Every occupied slot carries the number of the key that selects it, so the mapping stays readable once the row has collapsed. A selected empty slot is the one case where that number has nothing to sit beside — the collapse leaves a lone blank cell with no way to tell which key it belongs to — so it fills with its number, set large and centred where the item would be. The selection is a raised glass lens that glides between slots and stretches along its travel before settling, the way a liquid highlight does; it pops on switch and carries the attack-strength meter. The bar slides out of view when the player stops interacting with it and slides back in on slot switch, pickup, item use or when a screen is opened (delay is configurable). The offhand cell appears only when the offhand is occupied. The name of the item that has just been selected rises above the tray on its own plate, set in the launcher's accent like the rest of the interface; a rarity that means something — uncommon, rare, epic — still overrides that with its own colour, while an ordinary item no longer arrives painted white by the game's own styling.
*   **Status**: hearts, armour, hunger, air, stamina and mount health are replaced with a slim stack in a screen corner of your choice — the currency readout mirrors it across the screen and lines up with it — health at the bottom with its value to the left, hunger (or mount health) above it, then armour, air and stamina, which fade in only when they are relevant. Stamina is read from whichever movement mod is present — the parkour mod's own gauge and the weapon mod's separate bar are both switched off, so two competing readouts become one row in the pack's own style. Damage leaves a ghost trail that drains behind the current value and low health pulses. Absorption is counted into the health value itself rather than being reported on a line of its own below the row: a player who has just eaten an enchanted golden apple reads `36/20`, so the number the eye goes to is the damage the player can still take. The experience bar and level are not drawn at all; the horse jump meter still appears above the hotbar while riding.
*   **Pulse**: the trace beside the health value is a real ECG waveform, and its rate answers to both wounds and effort. Losing health pushes it towards two hundred beats a minute the way it always did; draining stamina pushes it to a hundred and fifty on its own, so a player who has just sprinted across an island watches his own heart settle before it is calm again. Exhaustion climbs quickly and falls slowly, which is what makes it read as catching your breath rather than as a meter. Wounds and effort do not add up — the louder of the two sets the tempo, so a wounded player who is also winded keeps the rate his injuries call for. The screen effects of EnhancedVisuals are driven from that same waveform. The pack holds the mod's own beat timer permanently out of range, which makes it stop deciding when to fire, and raises its effects itself: the `heartbeatin` sample a fraction of a cycle ahead of the R spike, then the `heartbeatout` sample with the red wash and the blur exactly on it, all through the mod's own textures, durations and volume. One beat of the line is one beat on screen, at whatever rate the line is running. Injuries own that channel: while health is under the mod's threshold the wash and the blur come with every beat at the strength its own formula asks for. Exhaustion never touches the screen effects — a winded player gets the heartbeat sample at reduced volume and a vignette that closes in from the edges of the screen, deepening with fatigue and swelling on each beat before easing back. The mod's configuration file is never rewritten — only its runtime timer is touched — and either half can be switched off (`heartbeatSync`, `heartbeatFatigue`). If EnhancedVisuals is absent the bridge simply never binds. Death stops the heart rather than racing it: the waveform collapses into a flat line over a third of a second, the beat lift and the flicker that rides on it go with it, the screen effects stop being raised at all, and the whole HUD settles into a steady alert red with no pulse in it. Respawning restores every one of those on its own — the line fills back in, the tint drains, and any exhaustion carried into the grave is cleared on the way out.
*   **Effects**: potion icons become compact chips under the minimap with remaining duration, sliding in and out and blinking before expiry.
*   **Boss bars**: rendered through `CustomizeGuiOverlayEvent.BossEventProgress` in the same slim style (used by the combat timer).
*   **Objectives**: a permanent strip at the top of the screen carries the score — points held by your team, the match clock, points held by the enemy — with a pill per point underneath. Pills stay on screen for the whole match, carry a muted team dot and a progress hairline, and light up while a point is contested or has just changed hands; world markers are small dots with a distance label. When one team owns every regular point, the unlock of the final point is announced with a tinted banner and a bell instead of happening silently.
*   **Lobby**: the countdown block arrives and leaves the way every other element does instead of being switched on whole. The card lifts into place as it fades in, its width and height follow whatever it currently holds, so the switch from the countdown to the grace notice glides rather than cuts, the bar drains through the same smoothing the capture bars use, every new second gives the card a short lift and the last five pulse, and the list of players still missing rides in under it and leaves the same way.
*   **Minimap and map screen**: the minimap is deliberately the one surface that is not made of glass — a flat opaque panel, because a refracted, blurred capture under a map made the terrain under it unreadable. The live coordinates sit on a flat grey plate sized from the same measurement the type itself is set with. Your side's base is marked on both surfaces as a ring in the zone's own colour with its label above it, clamped to the rim of the minimap once it falls outside, so the way home is readable without opening anything. Hairline grid, directional player arrow, and themed buttons and sliders. The map is drawn from float-precision region quads with clamped sampling and follows the interpolated player position, so panning and zooming stay smooth and seam-free. Terrain stays live: the server repaints chunks the moment they are built, mined, flooded or blown up and pushes them to every player in the dimension, so a crater on the far side of the map appears on everyone's minimap within a fraction of a second. Whatever the client has already walked is redrawn into the region textures the moment it logs in, so a known world shows its map straight away instead of filling in again chunk by chunk. That cache is kept per world rather than per client, so two single-player worlds no longer overwrite each other's map. What the server hands out is scoped to the team: chunks a player streams up are stored under his team and pushed to his teammates only, live repaints go to the teams that already know that ground, and a player on no team neither sends nor receives - he walks his own map. So a crater an enemy made shows up for his side the moment one of them loads it, and stays unknown to everyone else until they look at it themselves. Ground nobody has walked can be brought in on demand: an operator names a radius in blocks and the server reads every chunk around him, generating the ones that have never been visited, paints them and streams them back to him and to his team. The walk starts at the centre and spirals out, so the ground nearest the player fills in first, and it is metered by time rather than by a chunk count, because a chunk that has to be generated costs tens of milliseconds in the server thread. Chunks that arrive are drawn into the region textures as one batch and handed to the GPU once, instead of one upload of a megabyte texture per chunk the way a full map sync used to do it.
*   **Notifications**: every message the pack's modules send is intercepted client-side and shown as a stacked toast in the top-left corner instead of the chat. Each toast drains a bar showing how long it will stay, messages that carry a remaining time (capture cooldown, return-to-zone, surrender vote, quarry cooldown, airdrop timers, immortality) count down live in place instead of stacking a new toast every second, and such a toast now leaves after the time any message gets rather than sitting on screen for the whole countdown while its bar keeps telling the truth; while one of the pack's own screens is open the answer is written on a plate under that screen in the launcher accent instead of arriving behind it as a toast, and airdrop announcements linger ten seconds longer. Toasts about a point being taken from the defending team are tinted with the alert accent, pulse, and are refreshed by the server every second, so the countdown stays honest and the toast disappears shortly after the attackers are pushed off. Anything the HUD already carries never becomes a toast at all: the lobby countdown and the players it is waiting for, the surrender vote, the start and the end of a capture, and every payout, because the currency card flashes the amount it gained by itself.
*   **Chat**: the vanilla chat keeps its own layout and its own input handling; only its motion is taken over. The input line rises out of the bottom edge when the chat is opened, and it is drawn while the keyboard is already live, so the first keystroke lands whether or not the line has finished arriving. An incoming message pushes the stack up: the new rows are dropped below the last one and carried back into place, clipped to the bottom of the chat area so they slide out from under it rather than appearing in the empty band over the hotbar. Lines that arrive in the same tick travel as one, and a burst is capped, so a flood of messages never turns into a jump. History is handled apart from that, and per row rather than in bulk: opening the chat slides in from the left edge every line that had already faded out, in a fraction of a second, while the rows that were on screen a moment ago stay exactly where the eye left them, so a chat that is still talking is never jolted and a chat that has gone quiet is dealt out of the left edge in full. A message that arrives after that silence, with the chat closed, carries the whole block in the same way. History scrolled back by hand is left alone entirely. All three offsets are snapped to whole physical pixels, so type stays as sharp mid-animation as it is at rest. `chatMotion` turns the layer off.
*   **Typography**: the interface is set in Inter, shipped in three weights, and the wordmark in the title screen is set in a display cut of its own — Archivo instanced at `wght=900 wdth=125`, an expanded black grotesque, welded to Inter Bold for Cyrillic and everything else Archivo does not carry, so the one file behind the title face covers the whole character set at a single em. The greeting on first launch carries a third cut of its own, Inter instanced at `opsz=32 wght=300` — a light display face, the only thin type in the pack — built by `tools/build-hero-font.py`. All of it is under the SIL Open Font License; `tools/build-title-font.py` rebuilds the wordmark file from a downloaded variable font and the shipped bold cut, and `licenses/` carries the notices. Glyphs come from signed distance field atlases baked from the three cuts, so a letter is reconstructed from its outline at whatever size the screen asks for instead of being scaled up from a fixed bake. The same outlines are offered in five renderings, and the game asks which one to use on first launch, right after the visual mode. **Crisp** reconstructs the edge from the distance field in one sample, which holds a thin hard edge and is what the pack shipped until now. **Smooth** widens that edge over about three pixels and lifts the gamma to keep the weight, which is what a large monitor with a coarse pixel wants, since a one-pixel edge on a physically large pixel reads as a staircase. **Screen** abandons the field entirely: glyphs are rasterised through the platform outline engine at six times the size they are drawn, packed into an atlas as they are first asked for, and resolved on the fly by nine taps spread across the pixel footprint, so a pixel gets the share of the outline that actually falls inside it rather than a distance to the nearest edge. That is the same principle desktop text rendering uses, and it is the only one that reads as area coverage rather than an analytic edge. **Sharp**, which the pack now starts on, is raster too but does not spread the coverage: the taps are averaged over the pixel footprint, because a single tap under minification tears the stroke apart, and the result is cut by a threshold about a pixel wide, so the stroke comes out thinner than the area rendering and its edge lands on one pixel instead of fading over three. **Velvet** is the area rendering again, thickened where it counts: the stroke is strengthened once at bake time by blending each texel toward the peak of its eight neighbours, which fattens the stem without closing the counters, and the shader lifts small text more gently than **Screen** does. It costs one pass over a glyph for the life of the game rather than extra taps per pixel. Stroke weight is a knob rather than a property of the rendering: one value shifts the threshold in the raster renderings and the distance in the field ones, so the same three settings — thin, regular, heavy — read the same whichever of the four is chosen, and the wizard asks for it on its own page with the halo strength on a slider beneath the samples. All five carry identical advances and ink centres, measured to the pixel on screen, so nothing in the layout moves when the choice changes: the row sits in Customization under Interface, with the weight and the halo on sliders directly beneath it, and switches without a restart. Only the chosen rendering is resident; the others are built solely while the sample cards are on screen and dropped when they leave. Regular carries body copy, semibold carries names, values and item titles, and bold carries every label: widget captions, screen titles, zone markers in the world and the plates on the map. The TrueType path stays in the jar and takes over on its own if an atlas fails to load; what follows describes how that fallback keeps its edge. The pack ships its own typeface with a matching bold cut, baked at several resolutions. Text size is snapped so the baked glyph lands on the screen one texel per pixel, and at that point the atlas is sampled without any interpolation — a glyph is never stretched, never blended, so labels are as sharp as the game's own font at every GUI scale, and small text stays legible instead of turning into a grey smear. Letter spacing is exact: the game's TrueType loader counts a glyph's left side bearing twice, which pushes letters like `l`, `n` and `D` a couple of pixels off their pen position and leaves the gaps around them visibly uneven, so the shipped typeface carries no side bearings in its horizontal metrics and the ink lands where the design puts it. On top of that the pack sets type itself, one glyph at a time, advancing the pen in whole physical pixels — every letter sits on the pixel grid and the rhythm of a word is the same everywhere it appears. Widget labels use the real bold cut, and all text a screen or the HUD draws for itself — titles, list rows, tooltips, chat, item counts, damage numbers — is rendered in the same typeface rather than the vanilla one.
*   **Kill feed**: kills reported by TACZ and Superb Warfare are taken over from their own overlays and shown as ordinary toasts, so they stack with everything else instead of drawing on top of it. Headshots read differently from plain kills. The streak counter TACZ draws by the crosshair is replaced by one toast of the pack's own: the pack counts the kills itself over a window of fifteen seconds, every kill inside the window raises the number in place and starts the window again, and the toast holds for those fifteen seconds with its bar draining to the end of the window.
*   **Item facts**: tooltips carry what the pack knows about an item — the full weapon table for TACZ guns, nutrition and saturation for food, remaining durability for anything that wears out. Attributes contributed by ParCool and TACZ read as plain names, and bullet resistance from TACZ and Superb Warfare is mirrored between the two attributes, so a single piece of armour protects against both.
*   **Vehicles**: while a player rides a Superb Warfare vehicle the right-hand stack (ammo, microphone, currency) and the status card both lift above that mod's own vehicle panel instead of hiding underneath it. Only the docked instrument panel is measured, and only where it runs under our own column: the ammunition name, the gunner's reticle and the hit markers ride the aim point rather than the bottom of the screen, so counting them lifted the card halfway up the screen the moment the camera went to third person. What counts as the panel is assembled from the bottom up — the deepest thing the vehicle HUD draws in that column, then whatever touches it — so a widget floating clear above it is left out, and anything drawn fully transparent is skipped outright, since the panel reserves room with invisible placeholders it never fills.
*   **Main menu**: the panorama is replaced with a slow drifting light field on near-black, the wordmark, and one column of buttons in the pack's style. The wordmark is set in the display cut at wide tracking with no spaces of its own in the string, and it is underlined by a short accent bar measured off its own width rather than a fixed one, so the bar never outruns the letters on a narrow window. Under it the build line is a lockup rather than a caption: the words sit small and widely tracked between two hairlines that start a fixed gap from the measured ends of the text, so the three pieces stay centred on each other whatever the language sets. The field is evaluated per pixel rather than assembled from rings of geometry: layered noise is folded through itself twice, so the light gathers into drifting smoke and thin filaments that never repeat, and three elliptical cores wander through it on their own paths while the noise pushes them off course. Nothing in it has a visible edge: the falloff is a real gaussian and the shader dithers its own gradient, which is what keeps the dark field from breaking into bands. No overlay grain is laid on top of the screen - the ordered pattern it drew read as a dot grid on large displays. The pointer carries a soft halo that follows it with a lag. The build version sits in the bottom-right corner, set in the faint accent, and it is not a dead caption: every few seconds a crest walks along it, brightening and lifting each character as it passes while a short accent dash travels under the line at the same place, lit by the same off-screen halo the wordmark uses. The dash is placed by the pen rather than by a measured width, so it tracks the letters exactly, and the whole pass is skipped entirely between runs, which is what keeps a full-screen bloom out of the idle frame. On entry the interface condenses out of light. The screen is drawn once into an off-screen surface, and one full-screen pass rebuilds it. Nothing in the pass is built from a grid or from cells: a scalar field is folded out of layered noise warped through itself twice, laid over a slow diagonal ramp and a few drifting seeds, and a threshold walks across that field for the length of the animation. Where the threshold has not yet arrived there is nothing at all; where it is passing, the material is pulled in from a short offset along the same warp that shapes the field, held out of focus, and lit in the launcher accent, and it stays faint for exactly as long as it is still being carried, so nothing solid is ever drawn out of place; where it has passed, the offset and the blur are gone and the colour has settled back to its own. Because the field is noise rather than geometry the arriving front has no edge anywhere - it is a wandering tongue of light that crosses the wordmark, then the rule, then each row of buttons in turn, and the interface is simply there behind it. A thread of accent light rides the front itself, brightest at the middle of each pixel's own transition and gone by the end of it, and high-frequency noise scatters glints along it. Offsets, blur radius and drift are measured in interface units and multiplied by the GUI scale, so the effect reads the same at every resolution, and the sweep is calibrated to the measured range of the field so that the first material appears in the opening moments and the last lands on the final frame. At the end the pass resolves to the untouched capture and finishes identical, pixel for pixel, to an ordinary frame. A click or a key press cuts it short, and `menuIntro` turns it off. The same pass carries every screen the pack draws for itself, from the `/bc` panels to the shop, the customization window and the zone and mark managers, since all of them descend from one glass screen: they arrive the same way the title does, in under a second, and they leave by burning. On the way out the threshold runs backwards over a field whose ramp is radial rather than diagonal, so the hole opens at the centre and eats outward. Nothing is carried, tinted or darkened on the way out: the rim of the hole neither smears the rows nor lays a dark band ahead of itself, because either one reads as the interface fading rather than being eaten. What is left fragments into islands on its own, which is the threshold doing it and not any geometry. In a world the burn runs for a second and a half so it can be watched; on the title screen it keeps its old half second. Opening another of the pack's screens no longer cuts a burn short: up to three of them burn at once, each on its own clock, and the new screen materialises over them as it always did. A screen on its way out is redrawn every frame rather than frozen, so its glass keeps answering the camera while it goes. Under sharpness and splinter that is carried down to the piece: what shows through a shard is read from where that shard hangs now, not from where it broke off, so one that has drifted a third of a panel away shows the world behind its new place instead of the view it left with.
*   **Panels in the world**: a screen the pack draws for itself is bound to the camera the whole time it is open, so it sits on the frame exactly as a flat panel does and nothing about it moves when the world keeps running behind it. It detaches on the way out. The moment the screen closes, the panel is pinned to the spot in the world it was covering, two blocks out and square to the view it had, at a size that puts it on the same pixels it already occupied; the camera is free again, and the panel burns away in place and leans with the view instead of hanging on as a photograph of the last frame. What burns is a live frame, not a capture: the closed screen keeps drawing itself for as long as the burn lasts, flat and in its own environment, and only the finished composite is carried onto that plane. The two were independent all along - nothing about the content has to pass through the perspective for the panel to hang in the world. The environment a screen renders in - the substituted font, the muted vanilla widgets, the restyled scrollbars - is a single begin and end pair rather than a pile of event handlers, so a closed screen wears exactly what an open one wears, and the off-screen surface the pass draws into carries a depth buffer of its own, so a three-dimensional item keeps its faces in order there the way it does on the frame. The glass in the burning panel refracts the world as it is now, and it refracts it from where the panel hangs rather than from where it was closed: the sample is carried across by the plane's own homography, so walking away pushes fresh world through the glass instead of leaving the player's hand frozen inside it. The carry covers the whole scene the pass draws into, not just the panel's own sample, so an element with nothing of ours beneath it - the customization preview, the shop's search field, the buttons in its header - reads the world from where it now hangs rather than from where the screen was closed. Outside the burn that carry is the identity and costs nothing. Several panels can hang at once: closing a screen while an earlier one is still burning leaves that one where it was left instead of wiping it off the frame, and the only burn that gives way is a flat one, which has no place in the world and would sit exactly where the next screen opens. They stack by distance rather than by age: a panel hangs in a perspective of its own, so its depth compares with nothing else on the frame, and none of them writes depth at all - the nearest is simply drawn last, instead of an older one cutting its own rectangle out of a newer. The refraction capture is set aside for the length of each burn as well. It is taken once a frame and shared by everything drawn in that frame, and a closed screen redrawing itself replaces it with a capture of its own surface, which left a screen opened over a burning one refracting the burning panel instead of the world - a menu that arrived visibly darker than it settles. The whole thing is client-side; no packet carries it and nobody else sees it. The pass samples the capture by the coordinate it was taken at rather than by the pixel it lands on, so the pattern stays pinned to the panel, and its mask can never reach a pixel the interface did not cover. `worldPanel` in the config turns it off and burns the panel on the frame instead.
*   **Screens**: every vanilla screen, settings included, is carried over to the same style, and every one of them now opens the way the pack's own screens do — the world dims smoothly instead of snapping to a grey wash, and the content settles in from a slight scale. The title of a screen is no longer set on bare sky: it rides the same glass pill the toasts use, cut to the width of its own text, so it stays readable over a bright horizon. The dim and the capture are taken over at the screen's own background call, so screens the pack never replaced — the telemetry page, the world-saving screen, a mod's configuration page — stop falling back to the dirt texture. Buttons, sliders and scrollbars are drawn as the pack's own glass widgets — the original widget is hidden but kept alive, so input, focus and tooltips behave exactly as the game intends — and a single label size is used across the whole interface, so no two controls anywhere disagree about type size; a label too long for its button is clipped to the button and drifts, the way the game does it, rather than being set smaller than its neighbours. The dirt background and the list header and footer bars are replaced by the same drifting light field the main menu uses, running off the same clock, so walking from the menu into the options changes nothing but the content. Checkboxes and text fields are drawn in the same material, tooltips everywhere are recoloured to the pack's palette, and a widget that sits inside a scrolling list is clipped to that list rather than to a fixed band around its rows, which is what used to leave the far column of a mod's configuration page blank; the voice chat's own window plate is replaced by the pack's glass; and the treatment is extended to the configuration screens of the mods that ship with the pack — cloth-config, Embeddium, Distant Horizons, the voice chat, the movement mod and the rest — so walking into a mod's settings does not walk out of the interface. Screens that hold items (inventories, chests, workbenches) keep their own artwork. A widget lights under the pointer and, when the keyboard is driving, under the focus — never after a click that moved the focus onto it and left the pointer elsewhere, which used to leave reset and toggle rows lit long after they were pressed. Text fields are drawn by the pack rather than by the game: the line is set in the middle of the field instead of along its top edge, which is where the game puts it whenever the border is off, and the caret is a rounded bar in the accent that slides to its new place and stretches along the way rather than a blinking underscore out of the font. It stands after the insertion point rather than centred on it — centred, half its width lies on the letter before it and eats the stem of a thin one — and it carries no glow of its own, since a glow painted over the line eats the same letters and one painted under it chews the alpha of the off-screen surface a closing screen burns into. It holds solid for half a second after a keystroke before it starts breathing again, the selection is a soft accent slab behind the letters, and the field itself answers focus with an inner light and a hairline of accent around it. Whatever the field's own formatter paints — command syntax in the console block, for one — is kept. The measuring pen is shared with the game's own arithmetic for the click and the horizontal scroll, so the caret lands on the letter that was clicked however long the line is, and the plate around a field no longer reaches high enough to touch the caption above it. The tab strips the newer screens use — the one over world creation among them — are carried over as well: the black band, both seams and the dirt-textured tabs are gone, and a tab is a glass button with an accent rule under the selected one.
*   **Sound**: the interface has its own voice, and there are three of them. **Note blocks** is the original, mixed from tuned vanilla samples with nothing of its own in the jar. **Future** and **Pop** are sampled sets shipped with the pack — one synthetic and airy, one short and dry — with their own answers for hover, press, either direction of a toggle, confirm, refusal, a notification, grabbing and letting go of a slider. A cue is looked up in the chosen set and falls back to the note-block voice when the set has nothing for it, so the three are interchangeable rather than parallel. The set is asked for on first launch, where pointing at a card plays it and silences the button's own hover so only the candidate is heard, and it sits in Customization under Interface. Whichever is chosen, it clicks rather than plays: one dry tick per slot switch, separate answers for hover and press, a click per slider notch, screens opening and closing, effect chips arriving and leaving. Buttons and sliders suppress the vanilla widget click so only the pack's own sample is heard, and the hover cue has its own switch for players who would rather not have one. Only the signal that must cut through is tonal — a low bell for an alert toast; low health says nothing, since the heartbeat already speaks for it. Every cue is rate-limited, and `uiSoundVolume` scales or silences the whole layer. ExtraSounds is left in place and keeps every action the pack has no answer for - item clicks in a container, typing, chat, drops - but where both speak for the same thing the pack is the one heard: a container opening or closing, a hotbar slot switching, and an effect arriving or leaving are cut off on its side before it reaches the sound engine. The hook is applied only when that mod is actually installed, so nothing changes for an instance without it, and it steps aside altogether when the interface layer is silenced.
*   **Pause menu**: the mod list button is gone from both the title screen and the pause grid; the quit button moves up into the row it left behind and the row at the bottom becomes the match action — team select while the lobby is open, surrender once the player is on a side — so the two full-width rows stay symmetrical instead of leaving a hole where a button used to be. Advancements are greyed out while connected to a server. The dim a screen lays over the world covers the HUD with it, and it keeps covering the HUD while it fades back out after the screen closes, so the interface no longer snaps back to full brightness while the world behind it is still dark.
*   **Voice**: the microphone badge above the ammo card reads the voice chat's own state, and it distinguishes a muted microphone from a missing one — with no capture device present, or the mic thread refusing to start, the badge is joined by a plate saying so. Mute is only reported while voice activation is the active mode: in push-to-talk the mod ignores the mute flag, so showing it there left the badge crossed out while the player was audible to everyone. Group screens are refused outright. While the player is actually transmitting, a recording trace unrolls to the left of the badge: a running tape of ticks, tall where the voice is, dotted where it is not. Its samples come from the voice chat's own microphone stream rather than from a system loopback, so nothing but speech ever moves it — no Discord, no music, no system sound.
*   **Radio traffic**: when someone speaks on a walkie-talkie channel the player is tuned to, a card joins the right-hand stack for as long as the transmission lasts: a pulsing record dot, who is talking, how long they have been talking, a three-bar signal meter and the same recording trace, begun from empty at the first word rather than mid-tape. A teammate is named; an opponent on the same channel is not — their name is replaced by a shifting cipher of symbols that dances glyph by glyph, and the server never sends their name in the first place. The player's own transmission takes the top card. Who hears whom is recomputed on the server through the walkie-talkie mod's own routing, because the voice chat's static channel also carries groups, and the signal strength that rides along with it is quantised into sixteen steps so that interference cannot be read as an exact distance to an enemy.
*   **Radio voice**: the walkie-talkie mod passes voices through untouched, which sounds like the speaker standing next to the listener. Incoming radio is now filtered on the listener's client: the band is cut to a telephone one, the path is driven into clipping, and distance adds hiss, dropouts and a narrower band on top, so intelligibility falls off with range. A short burst of static opens each transmission. The strength, the filter and the meter all read the same number, and the whole thing is one switch and one slider in Customisation.
*   **Radio clicks**: the set itself is audible, not only the voice on it. Keying up gives the relay click, releasing gives the roger beep and the squelch tail, an incoming transmission opens with a squelch chirp and closes with its tail, and switching the walkie-talkie on or off in hand clicks in its own two-tone way. The samples are synthesised rather than recorded, band-limited to the same 300 Hz to 3.4 kHz path the voice goes through, so the clicks come out of the same speaker the speech does. Repeats of one signal inside a tenth of a second collapse into one, so a channel where four people key up at once still clicks once. It is its own switch in Customisation, independent of the traffic cards.
*   **Palette changes travel**: every colour in the palette rides its own transition rather than being swapped, so picking a preset, a dimmed glass or a reset glides over about four tenths of a second instead of blinking. The move is measured from the colour on screen rather than the previous target, since applying a configuration sets each colour several times in one call, and the first application after launch snaps, so nothing animates on the loading screen.
*   **Transmitting off the belt**: the walkie-talkie mod only sends voice from a radio held in hand, and a hand holding a radio is a hand not holding a weapon. A transmit key (Caps Lock by default) puts the radio the player already listens on — the best-range activated one in the hotbar or off-hand — on the air without taking it out; the key is free in both vanilla and the pack, at the price of Windows flipping the caps state on every press, which no mod can undo from inside the game. The key opens the voice chat's own microphone, and the client only claims that it is held: which radio, whether it is on and who can hear it is all decided again on the server, which also builds the listener list the audio thread sends to, refreshing it five times a second and immediately on the key press so no transmission loses its first syllable. Pressing it without a radio, with the radio switched off or muted, or with the voice chat muted or off, answers with a toast that says which of those it is. A radio held in hand still transmits the way it always did, and the two paths never run at once, so no one hears a doubled voice.
*   **Atmosphere**: the light field behind the menu is not a static backdrop but the pack's depth of field. Three values — a small push in, a vignette, and a softening of the field — are held on their own easings and handed straight to the field shader: the push is a division of the sample point, so it costs nothing and stays sharp, and the softening drops octaves out of the noise and renormalises what is left rather than blurring the frame, which is what keeps a procedural field from turning into porridge. It is applied to the cloud layer alone: the two noise fields that warp and swirl the sampling point keep their full detail, because softening those moves the point every cloud is read from, and the whole field slides across the screen as the mood changes — which reads as the animation being put on fast-forward. Each screen names the mood it wants: the title screen asks for none of it, the first-run wizard asks for all of it and takes about two seconds to get there, and anything opened over the menu — options, the server list, the world list, the customization window — asks for a lighter version that arrives in a quarter of a second, so the effect is already in place by the time the window is. What is being removed sets the pace of its own removal, so the wizard dissolves as unhurriedly as it gathered while a window comes back in about half a second — a little slower than it left, because the field brightening under a window that is still on screen reads as a flash rather than a release. The traversal is a timed one eased at both ends rather than an exponential chase: an exponential spends more than half its change in the first fifth of the time, which is exactly the shape that reads as a snap no matter how long the tail is.
*   **Glow**: large type is lit rather than outlined. The letters are drawn once onto a black canvas the size of the frame, run through the same blur pyramid the glass uses, and added back under the text, which is the difference between a soft halo and the eight offset copies of a glyph that a stepped outline is made of. The canvas is opaque black on purpose: blurring straight alpha drags emptiness into the halo and kills it. The strength of the composite is set through the shader colour rather than by writing the uniform directly, since the engine overwrites that uniform from the shader colour immediately before the draw — written the other way the light is silently always at full, which is what a glow that switches on rather than rises looks like. The pass returns the frame to whichever buffer was bound before it, so it works inside the off-screen the screens arrive through as well as on the main target, and it puts back the shader colour it found rather than resetting it: a layer that is fading out fades its own light with it, and everything drawn after the halo keeps the transparency of the layer it belongs to.
*   **First launch**: the title screen is not the first thing a new install shows. A greeting arrives instead, over the same drifting field and nothing else, and it is built the way a landing page builds a hero. It waits for the loading overlay to be gone first: Mojang's overlay draws the screen underneath itself through the last second of its fade, so a cascade started on the screen's first frame would half play out behind a red plate. Only the field is drawn while the plate is there — the title screen holds its own intro back the same way — and the greeting begins once the plate has. The wordmark comes in first, small and widely tracked in the display cut; an accent hairline opens under it from the middle outwards, by width rather than by opacity; the greeting itself lands third, set large in a light display cut of Inter at negative tracking, which is the one place in the pack where type is thin rather than bold; the line under it and the invitation to press anything follow, and the invitation breathes and floats on its own once it has landed. Everything on this screen is drawn off the pixel grid: the type is normally snapped to whole device pixels to stay crisp, which turns a slow drift of two units into eight visible steps. Each line climbs a little as it fades in and its tracking closes from a wider setting, so the type assembles rather than appears; a key or a click before all of it has landed lands it at once rather than being ignored. Once the type has settled it does not sit still: light walks along the greeting letter by letter, each letter lifting slightly and brightening as the crest reaches it, and when the crest has left the line a hairline draws itself under the first word of the line below, left to right, then retreats from the right as the next word takes its turn — and the last word keeps its rule and lights it in the accent before both fade out together, since a run that simply stopped read as a dropped frame. The rules are measured by walking the same pen the text is drawn with, glyph by glyph and rounding the same way, because a word measured on its own is not the width it occupies inside a tracked line, and the difference is enough to leave a rule visibly short of its word. The light itself does not switch on with the type: once the greeting has landed the halo eases up from nothing over about a second and a half. The wordmark above and the invitation below hold a steady breathing glow through all of it. Nothing of this begins before the field has finished gathering behind it. Answering it does not cut — the lines spread their tracking back out and leave upward while the first question rises from below, and every question after that changes the same way, one travel of a little over half a second with the widgets rebuilt at the midpoint, so nothing ever pops. Input is refused for the length of a turn, which is what keeps a double click from answering the next question. Nine questions follow, each a single choice with the reasoning written under it: the visual mode, the density of the glass, whether the glass takes its colour from the launcher theme, what the text is set in, the font rendering, how heavy that text is drawn, the interface sound set, the voice chat and the Discord status. The sound question carries the volume with it rather than asking twice: a slider sits under the three cards, and it needs no sample button, since it clicks at every notch in the interface's own voice. Any answer can be taken back - a step returns to the previous question, on a button beside the dots or on Escape, and the page slides back the way it came rather than forward. Three of them show what they are asking about rather than describing it — the text colour page sets the same three lines in each answer's own inks, so what is on trial is not the colour of the heading but whether the dimmed and the faint ink stay apart from it once the accent takes over, the font page draws its three samples in the actual renderings and drops the two that lose, the sound page carries a click and a hover probe inside each card, which play that set and nothing else — they answer no question and are silent in their own voice, so a player can hear a scheme before committing to it — and the glass colour question carries a swatch of each answer inside its button, drawn by the button's own skin so that it rises with it under the pointer and shrinks with it under a press rather than standing still while the button moves. The weight page is built the same way: its three cards are set in the weight each of them offers, and the halo slider under them moves the real knob, so the samples light up under the pointer as it travels. The voice page is not a card page at all but four rows that write straight into Simple Voice Chat — speakers, microphone, whether the microphone opens on its own or on a key, and which key — and it ends by marking that mod's own onboarding as done, so its screens never appear over the pack's. The key row waits for a key or a mouse button and takes Escape as a cancel rather than as a step back, and it goes dim while voice activation is chosen instead of leaving the page. The same four rows live in Customization under Interface, so a device can be changed later without going through another mod's screens. The glass density question is only asked of a player who chose liquid glass, since the other two modes have no body to dim; the voice question is only asked of a player who has the mod; skipped or answered, every step is written to `battlecraft/setup.json` by name, so a question added later is the only one a returning player is asked. Dots along the bottom of the panel count the questions and mark which one is open. The last answer is not a cut either: the running dot fades where it stands on the final question and a crest walks the whole row instead, lighting each dot in the accent as it passes, and the panel only starts burning once the crest has left the last one. Nothing in that is tied to a step number — the crest is measured off the number of dots, so a question added to the enum joins the finale on its own.
*   **Discord**: the pack reports to Discord over the local IPC pipe — the phase of the match, the team the player is on, whether a vote is running, and a button through to the repository — refreshed on every phase change and every half minute otherwise. It is a switch rather than a fixture: it is asked about on first launch, sits in Customization under Interface, and turning it off shuts the connection down instead of leaving a stale card up. The handshake that reads the player's Discord picture for the island is a separate thing on a separate thread, so the avatar survives the status being turned off.
*   **Customization**: a palette button sits in the bottom-left corner of both the title screen and the pause menu, and it opens the whole interface for editing. In the menu the screen keeps the drifting light field behind it; in game it dims the world the way the pause menu does. A live preview panel stands beside the controls and is drawn with the very calls the HUD uses, so a status card with a running ECG, a button, a menu row, a bar, a toast and the three levels of body text all answer to a slider the moment it moves. The glass tab opens with a switch that hands the glass colour to the launcher theme and with the colour of the glass itself, so the material is set where it is seen instead of from the colour list; the theme is mixed into the factory grey by a fixed share rather than replacing it, which is what keeps the top-to-bottom fall in density that makes a panel read as a body, and picking a glass colour by hand takes the switch off the same way picking an accent takes the launcher off the accent; one colour drives the whole body gradient and the darker bottom is derived from it, so a panel keeps its depth whatever hue it is given. The rest of the tab exposes the material itself rather than a quality switch: body density and panel opacity, edge softness, corner shape and both radii, the width and strength of the lens along the rim, its falloff, the centre zoom, how many rings it is cut into and how many of them fall on the edge, the colour dispersion, the depth of the blur pyramid with the kernel width of each pass, the travelling sheen and its period, and the spread, density and white mix of the halo around every letter. Ten presets set all of it at once — liquid glass as designed, clear glass with the blur switched off entirely, a thick lens with no tint, crystal for maximum refraction, frosted for a dense body, blur for clear panels over a blurred capture, plain for a machine that should pay for a gradient and nothing else, and the rest between them. The chosen preset is remembered and named at the top of the tab: resetting the glass returns every slider to that preset's own values rather than to the factory ones, and resetting everything at once puts liquid glass back. A preset also picks the path it is drawn through — the shader pane or the older ring path — and the sliders the inactive path cannot read are greyed out rather than zeroed, so a value set for one path survives a trip through the other. The colours tab covers the accent, all three levels of text, the alert colour, the menu background, panels, the trough, the stroke, the four zone colours and the default map mark; each opens a picker with an HSV field, a hue strip, an alpha strip that reaches the colour it is set on rather than being discarded, a hex field, a row of swatches, a pair of buttons that copy the value to the clipboard and paste one back from it, and a button that drops that one colour back to the theme. The picker is a window rather than a modal plate: it is dragged anywhere on the screen, several stand open at once, each carries a close cross and answers Esc, and the screen underneath stays live - rows still light up and take clicks everywhere a window does not cover, and nothing reaches them where one does. Clicking the row that opened a window closes it again. Windows arrive and leave through the same pass the screens use, and through whichever of the two motion sets is chosen: under light and burn they resolve out of a front that radiates from the window's own centre rather than the middle of the screen and burn away the same way, and under sharpness and splinter they focus in out of a blur and break into Voronoi shards that drift apart, lose focus as they go, fade one after another and hold a narrow accent-lit rim along every edge. The bottom of the tab carries a second button that clears every colour at once, so a palette someone has played with can be put back without hunting through the list. Two switches sit above the swatch rows rather than beside them: one paints every piece of interface text in the accent - the main, dimmed and faint inks all take its hue, each keeping the lightness step it has in the factory palette so the hierarchy survives the recolour - and the other does the same for the HUD alone - every element the pack draws over the world, the island among them - which is how it is drawn out of the box, and it leaves the menus and screens on the plain ink. A colour picked by hand for the text wins over the first of the two; the HUD switch wins over that hand-picked colour wherever the HUD is drawn, and a slot tint set in the HUD editor wins over all of it. The two switches are exclusive: the first already paints the HUD along with everything else, so turning it on drops the second and greys its row out with the reason written on it, and the row comes back the moment the first is off. Both travel to their new inks the same way every other tone does, since the HUD holds a wash of its own rather than swapping one trio for the other between two frames. Touching the accent stops the interface from following the launcher theme, and one button hands that back. A colour never lands in one frame. Every tone the interface draws from - the accent, its two quieter fills, both trios of text and the trio the HUD reads - travels to its new value over a little under half a second, and it travels around the hue circle by the shorter way rather than straight across the channels, because a straight line runs through grey and the interface washes out in the middle of the change instead of changing hue. Saturation is lifted a third of the way over the middle of that arc and set back down at the end, so the change reads as a colour sweeping rather than a colour dissolving. A step small enough to be a drag inside the picker is taken at once, so the whole interface still answers the cursor without a lag behind it; only a real jump - a swatch, a preset, a whole theme, a reset - is worth travelling. The same applies to the swatch in the colour list, and to the tint set on a single HUD element, which fades in and out of the element's own colour rather than replacing it. Nothing is written to disk mid-drag: the file is flushed a tick after the last change, and everything lives in `battlecraft/customization.bcfg` next to the instance. A fifth tab keeps the player's own presets: a name, four ticks for what the snapshot carries - glass, colours, interface, HUD layout - and a list on the left that applies, overwrites or deletes what is already saved. Each preset is one `.bcfg` file in `battlecraft/presets`, so it can be sent to another player and dropped back into the folder the button opens. Applying one lays out the sections it carries whole and leaves the rest of the settings alone, and a knob the file never mentioned falls back to its factory value instead of keeping whatever stood there before.
*   **Heartbeat flicker**: the status card lifts, whitens and tints itself on every beat of the ECG, which reads as the whole card flickering while the trace runs. It is off by default and switched on from the interface tab; with it off the beat still draws the trace, it just stops modulating the card, the reading and the alert tint, each of which holds its steady value instead.
*   **Interface editor**: there is no editor screen any more - the layout is edited in the running game. Opening the chat lifts every HUD element into an outline of its own, one after another rather than all at once, and the world keeps running underneath with nothing dimmed over it, so an element is judged against the frame it actually lives on. Nineteen of them are addressable - hotbar, item name, status card, ammo, microphone, currency, vision goggles, minimap, effects, toasts, the objective strip, the capture bar, knockdown, zone prompts, titles, the lobby countdown, the lobby warning plate, the island and the surrender vote panel - and one that is not on screen at that moment still gets a frame where it would sit, named and marked as hidden, so a layout can be arranged whether or not the match happens to be showing it. The grid itself is invisible until it is used: a dragged element that comes within reach of the safe frame, of either third of the screen, or of an edge or centre line of another element pulls that one line out of nothing in the accent colour and lets go of it again when the element moves on. Brought close to another element instead, it stops at a fixed distance - the same distance everywhere, for every shape - and a green seam appears along the touching side to say the two are now bound: the docked element holds that gap from then on, follows its neighbour when it grows, moves aside when it appears, and returns to its own place when the neighbour leaves the screen. Everything else is kept apart by a solver that runs every frame: a panel that has just appeared or just changed size holds its ground and the settled ones give way along whichever axis they are least clear of, each carried by a spring rather than snapped, so a widening ammo counter or an arriving toast pushes its neighbours out and lets them drift back on their own, and nothing is pushed past the safe frame - an element with no room left simply stays where it is. The selected element carries a handle at its top-left and bottom-right corner in the accent colour; dragging one resizes the element around the opposite corner and only ever uniformly, so nothing is stretched out of proportion. Three elements are docked from the start, because their place was never their own: the item name and the action bar hold above the hotbar, the effect chips under the minimap, and each of them falls back to its own corner when what it leans on is not on screen - which is what keeps their frames where the elements will actually appear rather than in the corner the anchor alone would put them. A dock of that kind is the element's own place rather than a decision of the player's, so the corrections that keep a stack in order still apply to it: the action bar stands above the room kept for the item name instead of sharing the hotbar's edge with it, and the solver refuses to push a docked element onto the thing it leans on, which is what used to seat a message card over the hotbar cells whenever both were on screen at once. A right click on empty space offers one line, resetting every position at once, and a right click on an element opens a small panel at the pointer - the element's name, a switch that turns that block of the interface off and on, opacity, a row of colour swatches with the theme default among them, a line that undocks it, one that centres it and one that resets it - and it grows out of the point it was opened from and closes on Esc. Its rows arrive in a cascade rather than together, each sliding the last few units into place a beat after the one above it, and they leave the same way in reverse. A row under the pointer warms rather than switching: the highlight fills in, the label brightens and steps a unit to the right. The switches slide - the knob travels its track and the fill grows behind it - and they are drawn with the switch corner shape from the customization window rather than the panel one, so they match the switches in every other screen instead of following the general corner setting. The swatch row carries one ring rather than an outline that jumps between colours: picking a swatch sends the ring travelling to it and a ripple opens out of it and settles, so the choice reads as one selection moving instead of two appearing. The panel is tinted from the text colour rather than the accent and sits well below it in brightness, so whatever palette is set, the writing on it stays legible. An element under the pointer answers before it is clicked: the outline swells slightly, gathers weight and lights a faint fill, and its name rises into place instead of appearing. One that is not on screen at that moment draws itself as a sample instead - a card the size of its frame with its name set in it - so it can be sized and placed against something that looks like the real thing; the minimap is the one exception and only ever lights its outline, since a map that renders on demand is a map that can be read when it should not be. Nothing is saved mid-drag: the file is flushed a tick after the last change, and closing the chat commits whatever was being moved.
*   **World and server lists**: the vanilla selection screens are replaced by a pair of the pack's own. A list column of glass cards sits beside a preview column that fills in as soon as a card is picked, a search box above the list filters by name or address as you type, and the actions live in the preview rather than in a row at the bottom. Cards slide in one after another, a title too long for its card scrolls itself, and a second click on a card is the same as pressing Play. Ping is drawn as five procedural bars instead of the vanilla sprite, and the preview column lays itself out from the height it is given, so it never runs under the buttons on a short window. Everything the vanilla screens ask before opening a world — the symlink warning, the backup prompt, the version confirmation — is asked in the same order.
*   **Loading screens**: connecting to a server, loading a world and reading level data all draw the same frame instead of the vanilla dirt background. A pixel mark assembles itself out of nothing along a jittered diagonal, each pixel dropping in from a few cells above, and once it is whole it breathes by a single cell and a band of light sweeps across it and waits off-screen before coming back. Directly under it runs a thin accent bar: a real fraction where the game reports one, and a smoothed pendulum where it does not, because a bar that runs evenly in a circle reads as a hang. World loading adds a mosaic of the spawn chunks below the caption, one square per chunk, coloured by how far that chunk has come.
*   **Boot screen**: the same frame covers the launch of the game itself. The loader's own overlay keeps running — it is what waits for the reload, calls back and takes itself off — but it is clipped to nothing while it does, so the pack's frame is the only thing on screen and the loader's screen never shows through it. Once the reload is done the frame fades on the vanilla schedule and the main menu ignites out of the dark behind it. The halo around the progress bar is drawn by hand there rather than through the blur pyramid, because the core shaders arrive with the end of the very reload this frame is watching: one path from the first frame to the last instead of an unlit bar that suddenly lights near the end. The window that FML owns before mods are loaded is still the loader's own.
*   **Lists**: every list in the pack scrolls as a window with a hard edge rather than a set of rows that appear and vanish whole. The rows on either side of the visible window are laid out as well, just beyond the edge, and every row is cut by the edge of its own column, so a row leaving with the scroll slides out and disappears the moment it crosses the line, and a row arriving is uncovered from that same line as it comes in. A row cut by the edge takes neither the pointer nor a click on its hidden half. Rows of settings, the side lists of the managers, world and server cards, shop sections and shop tiles all work this way.
*   **Hints**: hold the pointer on a setting and an explanation unfolds from under the cursor in a small glass window of its own. It stands entirely below the row it explains, or above it when there is no room, so it never covers the control being read, and it slides along as the pointer moves across the row. The motion is its own — a short overshoot on arrival and a plain fade on the way out, nothing like the way screens materialise — and because it is drawn inside the same offscreen stage as the rest of the screen it burns away with everything else when the screen closes and folds into the world along with it. The text comes from one lang key per setting, so an explanation is added by writing a line, not by touching a screen; a setting that needs none simply has no line.
*   **Search**: every panel the pack draws for itself carries a search box in its header, to the right of the back button. Typing filters the rows of the open tab as you go, keeping the heading of a group only while something under it still matches, and the panel shrinks to what is left rather than leaving a field of empty glass. The search is not confined to the tab being read: rows that match on the other tabs of the same screen are listed underneath their own tab name, and opening one switches tabs with the query intact. The box has a plate of its own rather than the shared one, so nothing is drawn twice under it; it lifts into place, the lens icon takes the accent as the field is focused, and an accent hairline grows out from the middle of the plate to both ends. Escape clears the query before it closes the screen, unless a row is in the middle of taking typed input of its own. Tabs that lay their rows out by hand instead of through the shared placement - the saved presets page, the create pages of the zone, mark and shop managers - simply do not show the box, because filtering there would promise something the page cannot do.
*   **Announcements**: an operator can put a message in front of chosen players. The recipients are picked as a set rather than one at a time: everyone on the server, any number of scoreboard teams, any number of named players, and a player caught by both a team and a name still sees it once. The message is written into a field that lives as a row of the list, so it scrolls and is searched with everything else, and the delivery is a client request the server checks again on arrival - permission, rate, and the length of the text. It can arrive as a notification in the corner, as a plate in the middle of the screen with the same weight as the final-point unlock, or as both. `/bc announce all|team|player` does the same from chat with full completion of teams and player selectors.
*   **World scan**: Explosion Overhaul indexes the world for lamps, dripstone and glass on the first entry, and its own overlay for that is taken off the bus entirely - prompts, guide pages and the progress readout. What the player sees instead is a card in the pack's own material, placed like any other HUD element and editable in the layout editor: the title, the tally of what has been found, the remaining time as the other mod measures it rather than a timer of ours, and a progress bar that eases towards the real share instead of stepping with it. The card slides in and out with the scan and settles into the accent when the pass completes.
*   **Pickers**: a row that steps through a list of values answers the click itself. The arrow under the pointer grows, the pressed one shrinks and shoves itself a couple of units in the direction of travel, and the value slides out of the box the way the list moved while the new one slides in behind it, clipped to the space between the arrows. The explanation under the row belongs to the value rather than to the row: each option can carry its own text, and when the value changes the old explanation fades out at its own pace instead of being rewritten in place, then the new one arrives after the usual dwell.
*   **Scaling**: the whole HUD compensates for the game's GUI scale, so it keeps the same physical size at scale 1, 2 or 3, and a multiplier on top of that is one of the sliders in the customization screen.

Everything the customization screen touches is stored in `battlecraft/customization.bcfg`, a json document behind an extension of its own. The reader never trusts the file: a value of the wrong type costs its own field and nothing else, a value out of range is clamped as it is read, a key this build does not know is carried through untouched so that a trip back to an older jar does not erase it, and a file that will not parse at all is moved aside as `customization.bcfg.broken-<stamp>` rather than overwritten. Presets keep a snapshot of their own tuning inside the file, so retuning a built-in preset in a later build reaches every player without eating the sliders they moved by hand. What remains in `config/battlecraft-hud.toml` is the rest of the client options: auto-hide toggle and delay, empty-slot collapsing, hotbar slot numbers, glass refraction, interface sound volume, hover cue toggle, the main menu intro, toast notifications, the two heartbeat switches described above, and switches to fall back to vanilla status bars, effect icons or boss bars.

## Modules Included

1.  **Airdrop Mod** (`/airdrop`): Handles scheduled loot drops and loot caches, both filled from named loot tables in `config/airdrop_loot/<name>.json`. Tables are edited in the loot editor (`/airdrop editor`, or from the airdrop panel): entries are tiles you drag into place, items come from your inventory or from the full item list, chance runs on a logarithmic slider from 0.1 % to 100 %, and a test roll fills a 27 slot box with the same code the server uses. By command an entry is added by item argument, from the hand (`loot <table> hand <min> <max> <percent>`) or from an inventory slot, carrying the whole stack: enchantments, attribute modifiers and anything `/ie` has written. Guns take attachments in place with `loot <table> <index> attach <attachment>`, completed from what the weapon actually accepts — TACZ attachments are checked against the gun's own compatibility rules and SuperbWarfare slots against the levels that gun declares, and a refusal says whether the item is not a gun, the attachment is unknown, or it simply does not fit.
2.  **Capture Points** (`/capturepoint`, `/finalpoint`): Implements team-based spatial capture objective gameplay. While a point is being taken from its owner, every member of the owning team is warned once a second with the time left before the point flips. Regular and final points share the same zone geometry: a circular or square footprint picked at creation or later with `setshape`, sized with `setradius` and bounded vertically with `setheight` / `resetheight`. Points only run while a match is on: in the lobby nothing arms, nothing ticks and the key answers that the match has not started, so a team can no longer walk the objectives — and collect their income and buffs — before the round begins.

    Each point carries its own capture mode, set with `setmode` or from the point manager, and the classic one — a single attacker who presses the key inside the zone — remains the default. An automatic point needs no key at all: five seconds of standing in it arm the capture, the prompt naming the key is not drawn there, and leaving before those five seconds are up drops the arming back to nothing. Relay keeps the single attacker but hands the accumulated progress to a teammate standing in the zone the moment the attacker falls, and picks up a later arrival the same way instead of leaving the point dead. The squad modes make the whole attacking team the attacker: everyone in the zone glows in their team colour, anyone who walks in joins, and the capture only stops once the last of them is off the point. The contest modes open the point to every team at once — the side with the most players on the point drives it, every rival head subtracts from that lead in proportion (four against three moves at a quarter speed), and equal numbers freeze the capture until somebody dies. Both the squad and the contest modes come in a key-started and a walk-in variant.

    Progress is never dropped in one step. A capture that loses its attackers rolls back, and each point carries four percentages for the arithmetic: how fast it is taken, how fast it rolls back when it is left alone, how fast it rolls back while a rival stands on it, and how fast it rolls back once the point already belongs to somebody. The bar has to reach zero before another team's capture starts from there, so a point is always neutralised before it is taken. A player who steps out of the zone keeps a place in the capture for three seconds before being written off, but stops counting as an attacker the moment the edge is crossed: with nobody left standing inside, the bar freezes where it is instead of filling itself during the run back, and the HUD says so. It resumes on return and rolls back once the grace runs out. This holds for all seven modes, they share the same tick. What the block says while all of that happens is two pieces rather than one line: the point and the percentage on the left, and the state — PAUSED, ROLLBACK, STALL, the head count of a contest, the countdown before an arming point starts — as a tag after a separator. The tag is what moves: it rises out and the next one comes up from under it, the card widens to the new word instead of jumping to it, and the percentage ticking underneath changes nothing. They used to share one translated string, which made a state change indistinguishable from a number change and put both on the same frame. The glow that marks whoever is taking a point is a rule now (`capture_glow`) rather than a fixture — it is server-side, since the effect is on the player and every client sees it, so hiding it from one screen was never an option.

    A player who is knocked down counts for nothing while he is on the floor: he is not an attacker, he does not add a head to his side's numbers, and he is dropped from the capture the moment he goes down rather than after the three-second grace. The bar itself outlives the membership: an attacker who walks out alive keeps it on his screen and watches the rollback drain to the end, and it only leaves him when the attempt is over, when he dies, or when he is knocked down.

    Opening a capture puts the initiating team on a cooldown of its own — for that point, or for every point, whichever the point is set to — and it is charged only when the attempt is lost. Joining somebody else's capture never charges it: a team on cooldown can still walk onto a point another team opened, fight for it and take it, and dying there costs it nothing, because the attempt was not theirs to open.

    The reward is split one of three ways, per point: the full reward to everyone who took part, one reward split evenly among them, or one reward split by contribution — time held on the point plus kills taken on it or around it, remembered across death, and paid to nobody at all if the capture fails or another team finishes it. A share owed to a player who is dead or offline waits for him and is handed over when he returns.
    Block protection covers a point's whole footprint and now carries two switches beside it, both in the point manager and under `capturepoint protection`. `breakplaced` lets anyone break what players have put down inside a zone while everything the map itself carries stays sealed: a block placed inside a point is remembered by position and dimension, saved with the points, and forgotten again the moment it is broken. `denyplace` goes the other way and refuses placement inside a zone at all. The two are exclusive, since remembering player blocks means nothing where none can be placed - turning one on drops the other, and the row of the one that lost says why it is dead.

3.  **Combat Timer** (`/kt`): Implements PvP tagging, combat logging prevention, and safety timers.
4.  **Damage Indicator** (`/dmgndctr`): Numbers for the damage you deal, drawn over the target by the interface layer. Hits on one target inside a server tick arrive as one number, a critical is a real vanilla crit or a TACZ headshot, and the look is set in the customization window.
5.  **Immortality** (`/immortality`): Temporary invulnerability, safety, or spawn protection logic.
6.  **Item Modifiers** (`/ie`): Command suite to dynamically modify or scale item properties. An attribute amount is a fractional figure rather than a whole one: the row in the `/ie` screen steps a tenth at a time and takes a typed value down to a thousandth, so an eighth of a heart or three hundredths of a point of speed is set from the screen instead of only from the command line, and what is sent to the command is the exact figure with its trailing zeros trimmed.
7.  **Kill Reward** (`/killreward`, `/kr`): Grants custom items or currency configurations on player eliminations.
8.  **Knockdown Mod**: Implements a downed state system for players, allowing revives, self-revive injectors, and surrender mechanics. Its block — the bleed-out timer, the revive and surrender prompts, the progress of whichever of them is running — is drawn after every other mod has finished with the frame, so the full-screen blur EnhancedVisuals runs on a dying player no longer smears the one panel he has to read. The rest of the HUD stays under that blur, which is the point of it.
9.  **Minimap**: A custom client-side spatial radar and global map with team marker synchronization, fallback local scanning, spatial dithering, height scanning, offline-persistent caching, and server-driven live terrain updates shared inside a team. An operator can upload an explored map from the Map panel of `/bc` and hand it to everyone, to one team, or to a single player; a map uploaded for everyone is stored with the world and handed to every player who joins later. The same panel loads terrain rather than sharing it: `/bc map load <32..512>` and the Load tab walk the area around the player, and `/bc map cancel` stops a walk that is running. A walk is dropped when the player changes dimension or logs out, and the map panel reports how far it has got. The minimap settings, reached from the map screen, carry the other half of it: any player can pull the server's map down again - the shared one plus his own team's, never an enemy team's - or forget his own copy, which drops the chunks he has and deletes his cache file for that dimension. An operator sees two more rows there: hand his own map to everyone, wipe the shared map of the dimension, or wipe every team's map of it, files included. Each of those arms itself on the first click and acts on the second, since none of them can be undone. A wipe is a server-side one: nobody's client is told to forget what it walked itself. A marker landing on the map is announced by the map itself: the point swells and settles while two rings walk out of it and fade, on the minimap and on the full screen alike, and it does so for a personal marker, a team marker of one's own and a team marker somebody else has just dropped. The flash is driven off the marker moving rather than off the packet, since the server sends the whole list every time and a new marker is otherwise indistinguishable from one that has been standing there all round.
10. **Quarry Mod** (`/quarry`): Automates localized resource extraction, and every node it owns is drawn by the pack instead of by the vanilla block renderer. A registered ore wears a faint light along its own edges that breathes slowly and fades out past twenty-six blocks. Mining one leaves a hole in the rock rather than a bedrock plug: the cell is held by an invisible, unbreakable, unpushable block of the mod, and inside that hole a small soft orb hangs over a thin progress ring, while a level of light rises up the walls as the cooldown runs down. The break and the return each send one soft wave of light through the cell, and every refusal - the wrong tool, a cell somebody else claimed a tick earlier, a knock on a hole that is still cooling - eases the cell to red and back. All of it is one procedural core shader over four static meshes: no geometry is built per frame and the whole animation rides uniforms. A plate shows up only within five blocks and only when the cell is in plain sight: over a cooling hole it counts the time left, over a live ore it states its drop multiplier, and both collapse into a dot once the crosshair leaves them.

    The client is told only about ore it could already see: nodes within forty-eight blocks that have at least one face open, capped in count and re-sent only when the set around the player changes, so the visuals cannot be read as an x-ray of the map. The rest is guarded on the server. The cooldown is claimed atomically before the drop is handed out, so two break packets landing in one tick no longer pay twice. The tool is judged by the block's own vanilla requirement against the tool in hand instead of a hand-written list of pickaxes, which is what let a golden pickaxe take ancient debris. A drop that does not fit the inventory falls at the player's feet instead of disappearing. Mining a node wears the tool and costs hunger like any other block, and the quarry hears the break after the lobby, zone and capture point guards, so a protected point protects its ore too. Explosions drop quarry blocks out of their affected list and pistons refuse to move them, because either one used to take a node off the books entirely.
11. **Sell Mod** (`/sell`): Integrated shop commands for item liquidations. The currency item is chosen with `/sell setcurrency <item>`, which completes over every registered item including modded ones, and prices with `/sell price set|remove`. Both are pushed to clients so the HUD can show a currency chip: the item icon, the balance carried in the inventory and the value of everything sellable currently held, each written as stacks plus remainder (`5×64+32`). A sale floats the gained amount above the chip.
12. **BattleCraft** (`/battlecraft`, aliased to `/bc`): One command tree covers the mini-game, the zones and the shop; `/bc` is a Brigadier redirect onto the same root, so both names resolve to identical nodes, permissions and completions. Implements the complete game lifecycle of the "Battlecraft" mini-game. Features lobby phase, dynamic team selection via custom ESC menu, automated mod control (disabling sell, quarry, and killreward mods in lobby), capture point HUD filtering for spectators, late-joiners warning system, IP-based anti-abuse protection with UUID-only session reconnects, team surrender voting, execution commands on start/stop/surrender, asynchronous Discord RPC presence integration, and the shared HUD layer described above.

    Sides are whatever the scoreboard holds: every team the server has declared shows up as a column on the select screen, sorted by name, two or ten of them, and the column strip measures itself against the window instead of assuming a pair. Membership belongs to the pack alone, so `/team join`, `/team leave` and `/team empty` are refused for anyone below operator level 4 and a player who reconnects during the lobby is dropped from whatever team he carried in, which keeps the roster and the screen in step.

    Every discipline described below is a switch rather than a decision baked into the jar. `/battlecraft rules` opens a screen of them — client restrictions, combat, parkour — and `rules set <rule> <on|off>` does the same from a command; the state lives in `config/battlecraft-rules.json` on the server and travels to every client on join and on change, so turning one off takes effect immediately and needs no restart. The list covers first-person lock, debug keys, advancement, mod-list, resource-pack and voice-group screens, spectator lighting, sights/firing/reloading dropping to a walk, the zoom lock, projectile chunk escort, holstering during parkour, the dodge fire block, sliding and climbing with a gun, the prone-spam stamina penalty, the jump and the dodge while the sights are up, the stamina cost of sprinting, the glow on whoever is taking a capture point, and the enchantment glint, which the server can put out on every client at once.

    Client-side discipline is enforced while connected to a server: the camera is held in first person — the perspective key is swallowed, so no one peeks around a corner in third person — hitboxes, chunk borders and the chunk reload key are refused at the keyboard handler and any state left enabled from single player is cleared each tick; the advancement, mod list and voice-group screens are blocked; resource pack selection is blocked everywhere, since packs are chosen by the launcher rather than in game, and the pack button in the options screen is greyed out rather than silently refusing to open. The settings screens of the other mods are closed too — the pack ships their values, and a player who edits them mid-game is playing by different numbers — and they are closed by screen class rather than by key binding, since the mod list reaches them as well and a key can always be bound again; editing those configs means editing the file. Blocking the screen is not the whole of it, because a pack switched on before the session is already loaded: on a server with the rule on, every pack the player put in `resourcepacks` is switched off and the resources reloaded once, packs supplied by the launcher, the mods and the server itself are left alone, and the client reports what it removed. Those player packs are recognised by where they come from rather than by their source flag, since the pack carrying every mod's own resources shares that flag, and a pack counts as refused only once it has survived an attempt to remove it — a reload is not instant, and reading the list in the middle of one accused a client that was doing exactly as told. The server writes that report to the log and to the operators online, tells the player in chat what was turned off, and disconnects anyone whose client kept a pack or sent no report within half a minute. The wait is only ever placed on players the guard can answer for: the guard runs on a foreign server, so the host of a single player or open-to-LAN world is never asked for a report and never disconnected for the silence of a watchdog that was never meant to speak at home. The glint rule works the same way from the other end, and it owns the vanilla settings rather than a copy of them: `hasFoil` is answered once for the whole game, so nothing enchanted shines in hand, in the inventory, on the ground or on armour, while glint speed and glint strength are held at zero on the client and their rows in the accessibility screen are greyed out with the reason on them. The values are held in memory rather than written to `options.txt`, and they are put back the moment the rule lifts or the player leaves the world, so a session on a server does not take a setting away for good. Memory alone is not enough, since the game writes that file itself when it closes: a snapshot is kept beside the client's configuration and read back on the next launch, so even a session that ended in a crash returns the player's own glint speed and strength. Editing the file changes nothing, since the values are clamped every tick, and a client that reports the glint still running is disconnected like one that kept a resource pack. Both rules apply in single player too — the rules there belong to the player, who turns them off in `/battlecraft rules` rather than being told the rule does not count at home.

    The configuration files of the pack are checked on join under the same discipline (`check_configs`). The reference is taken from a real client rather than written by hand: `/bc configs snapshot` asks the operator's own game to walk its `config` folder, hash every file and send the list back in batches, and what arrives is stored with the world. The pack's own files are left out of the walk — the interface configuration, the rules and the module switches are written per player and in single player — and anything else that a player is allowed to change is dropped from the reference afterwards with `/bc configs forget <file>`; `/bc configs list` prints what is watched, `/bc configs clear` takes the whole reference off and with it the check, and `/bc configs recheck` asks everybody again. A joining player is sent the list of paths and answers with one hash per path in the same order, which is what keeps the report inside the 32767 bytes a client packet may carry; the list is remembered per player, so a reference edited between the question and the answer never shifts the meaning of a position. A file that differs, a file that is missing, a report that does not match the list and half a minute of silence all end the same way: the operators online and the log are told which files went wrong, and the player is disconnected with them named. The paths are read on the client under the configuration folder alone — a path that climbs out of it is refused — and the host of a single player or open-to-LAN world is never asked, exactly as with the resource pack guard.

    Weapons and movement are tied together across both weapon mods. Sights and reloading both drop the player to a walk: the sprint and dash keys are released, the parkour dash is cancelled in flight and refused a fresh start, and the zoom mod is held down while the sights are up. Keys are read as bindings rather than as fixed codes, so rebinding movement or attack changes nothing, and a key held down through the whole aim resumes on its own once the sights come down. The gun mod steers its own sprint flag every tick, so the sprint is stopped through the switch it exposes rather than by fighting it — otherwise the player kept running behind the scope. The parkour mod is refused ledge climbs, vaults and cliff grabs while the player sprints with a weapon in hand, so a rifle does not vault a wall, and a slide is refused outright with a gun in hand. While any move that needs both hands is running — climbs, vaults, wall runs, rolls, dives, slides — the held item is not drawn at all, in first person or on the player others see, and the fire and aim keys are held down until the move ends. A dodge keeps the weapon visible but still swallows the attack click, so a roll cannot be used to fire from an unhittable pose. If the bridge to the parkour mod ever goes silent mid-move, the hold releases itself after four seconds rather than leaving a player unable to shoot. Toggling prone is metered: three switches inside three seconds are free, and every one after that drains stamina by a share that grows with the spam, so shrinking the hitbox on a hotkey costs what it is worth. Plain sprinting is charged too. The parkour mod bills only its own dash, and a player holding a rifle is refused that dash outright, so running with a weapon cost nothing at all; every sprinting tick is now measured against the dash's own rate — eighty-five per cent of it empty-handed, a hundred and five with a weapon — with whatever the dash has already taken subtracted, so the two never stack. The charge is made on the client because that is where the parkour mod keeps stamina: the server's copy is a mirror the client overwrites every tick, and a deduction made there was never seen by anyone. Both shares are settings — `sprintStaminaDashPercent` and `armedSprintStaminaDashPercent` — and reach the client with the rules. A sprint jump is billed for the whole flight rather than for the few ticks the boots touch the ground: leaving the ground with upward motion opens a leap, and the charge runs until the player lands or drops the sprint, so hopping down a road costs what running it costs, with a weapon in hand as much as without one. Stepping off a ledge is not a leap and is not charged, and swimming, riding, elytra flight and ladders stay outside the count entirely. The jump itself carries a flat toll on top of that, one per cent of the gauge empty-handed and seven tenths of one with a weapon — a rifle already leaves a player short of breath — taken the moment the boots leave the ground and taken in every case, standing still, walking, sprinting or dashing, so bunny-hopping across an island is no longer the cheap way to cross it. Both tolls are settings like the sprint shares, `jumpStaminaPermille` and `armedJumpStaminaPermille`, and the stamina group of the settings tab steps them a tenth of a per cent at a time or takes a typed figure with a decimal point; either one set to zero switches its half off. Death clears the debt — a player who dies winded comes back with a full gauge and the exhaustion lifted, the refill riding the first second after the respawn because the parkour mod hands the new body a stamina object before it knows what its maximum is. Ordnance from either weapon mod carries its own chunk ticket while it flies: the chunk under the shell and the one it is about to enter are forced for the length of the flight and released the moment it lands, dies or ages out, and tickets left by a crash are dropped when the level loads. Rifle rounds are left alone — they are gone within a second and would only crowd out the shells that matter — so a projectile is escorted only while it is explosive or slow enough to reach the ground.

    Adrenaline out of Survival Instinct is worth more than the effects printed on it, and it is no longer free. While a syringe holds - forty-five seconds - stamina recovers twice as fast and every action costs half of what it usually does; an injector runs thirty-five seconds at three quarters more recovery and a quarter off the cost. The recovery half is written as a modifier on the parkour mod's own recovery attribute, so the boost rides the arithmetic the mod already does instead of a second timer topping the gauge up behind its back. There is no attribute for what an action costs, so the discount is refunded rather than deducted: the client watches the gauge fall each tick and gives back the dose's share of the drop with the fractions carried between ticks, which covers everything that spends stamina - the parkour mod's own moves as much as our sprint, jump and prone tolls. The heart goes with it: the trace on the vitals card and the beat in the ears run faster than any wound drives them, and the edges of the screen darken along with them - the same veil exhaustion draws, but breathing with every beat instead of sitting still, while the blur and the low-health overlay stay tied to wounds alone. The third dose inside three minutes is an overdose and is paid for with Poison II for fifteen seconds and Nausea II for ten. Death clears the count, a knockdown does not, so a squad cannot reset the meter by dropping to the floor and being picked up. Both items carry all of it in their tooltip.

    Every wait in the lobby is a visible countdown rather than a guess. The team screen shows the time left before the match starts, the time left before an undecided player is placed automatically, the hold added when somebody joins late, and the cooldown on switching sides. The first pick is free; every switch after it is locked for `teamSwitchCooldownSeconds` (30 by default), and the join buttons carry the remaining seconds while the lock holds. Once the match starts the screen closes itself and the server refuses further picks; a player who connects mid-match gets the screen for `matchJoinChoiceSeconds` (20 by default) and is placed into the smallest team if the timer runs out. Countdowns travel as remaining ticks and are interpolated client-side, so they stay correct no matter how far the server clock is from the player's.

13. **Zones** (`/battlecraft zone`, `/battlecraft shop`): Bases, safe zones and shop zones as one geometry layer, drawn as a translucent volume with a ring baked onto the terrain — both the ring and the foot of the wall are sampled roughly once per block of the perimeter and follow the ground, so a step in the terrain is a step in the boundary rather than a slab hanging in the air, and a crater blown into the ground under a zone is picked up within a few seconds, plus a world label per zone. Zones stay invisible until the match is running, so the lobby is not covered in walls of colour. A label is faded in and out rather than switched — it rises into place as it comes into view and sinks away as it goes — which is what the shop label needed most, since it only stands while the player is inside a base and used to vanish on the frame they stepped out of one. The shop zone opens a browser with sections, subsections, a spinning preview of the selected item and its price both on the tile and under the model; solid models turn on their axis while flat items sway instead, which keeps a sword or an ingot readable rather than vanishing edge-on once a frame. A model is scaled to its own bounds, so a long rifle fits the frame instead of running off it, and a vehicle stored in a deployment container is previewed as the vehicle itself — sized from its entity type and rendered with its own depth pass — rather than as the crate it ships in. The panel also states what the thing needs before it works: a weapon names the round it feeds on, and a vehicle names every gun it carries with the shells each one takes, read out of the mods' own data rather than a table of ours, so a cannon with armour-piercing, high-explosive and canister shells shows all three and an energy weapon says so instead. Above that a vehicle carries its power line — the charge its cell holds in FE and the battery packs that fill it, taken largest first, so a main battle tank reads as two medium packs and a wheelchair as a single cell. Passenger machine-gun stations come out of the data unnamed and by the half-dozen, and their rounds are folded into one line instead of being repeated under six headings. A tile the player cannot afford leaves the buy button dead and states the shortfall instead of sending a purchase the server will refuse. The row of tiles carries the same margin on both sides, the scrollbar is wide enough to be taken hold of and dragged, choosing another tile crossfades the selection instead of switching it on the same frame, and a weapon whose attachments and statistics do not fit the panel is scrolled rather than cut off. The answer to a purchase is written inside the screen, not thrown behind it. A name too long for a tile is set a size down and over two lines rather than run edge to edge across the card, which read as text escaping it; only a name that will not fit even then is scrolled, and its ends fade out instead of being sliced by the tile. A long item name is set over as many lines as it needs inside the panel instead of running off both of its edges, and the whole browser is written in the live ink rather than the muted one, the section and the department the player is standing in included. In the admin screens the notice that no section exists yet is centred over the column of rows and wrapped to it, so it no longer lies across the list beside it. Sections, departments and single items can each be limited to a set of teams, which is how one map carries a separate shop per side: what a team may not buy never reaches its client at all, and the server checks the limit again when the purchase arrives rather than trusting that it was hidden. The whole access map is edited in the admin screen — pick the section, the department or the item, then tick the teams — and the commands underneath it stay available. An item also carries a line of its own writing: `shop item describe <section> <entry> <text>` sets it, the same command without a text takes it off, and the admin screen has a page for it — pick the item, type the line, save it. It is shown at the head of the notes under the model, above whatever the mods themselves say about the thing, which is where a rule of the map ("one per round", "leaves no crate") belongs.

    Each zone carries a set of rules, edited with `edit <id> rule <rule> allow|deny|default` and listed with `rules <id>`. A rule left alone follows the default for the zone's type, so changing the type does not silently discard a deliberate setting, and only the deliberate ones reach `zones.json` — keyed by name, so inserting a rule into the enum never reshuffles what is already on disk. The rules are `invulnerable` and `pvp` (on and off respectively inside a base, scoped to the owning team), plus `block_break`, `block_place`, `explosions`, `mob_spawn`, `interact`, `item_drop` and `hunger`, all permitted everywhere by default. Two more, `owner_block_break` and `owner_block_place`, are exemptions rather than gates: denied by default, and when allowed they let members of the zone's owning team build where `block_break` / `block_place` are otherwise denied, which is how a base is sealed against everyone but the team holding it. An exemption needs an owning team to mean anything, and where zones overlap every zone that denies the action must grant the exemption before it is allowed. Denying `explosions` strips the affected positions and entities out of the blast before it resolves, so a zone survives anything routed through the game's own explosion — TNT, crystals, SuperbWarfare and TACZ ordnance alike — rather than only the hits that arrive as a player breaking a block. Creative players are exempt from the building rules. Rules travel to the client along with the zone, so a screen can read them without a round trip.

    Every command with branches has a screen behind it, and a screen reads live state rather than the snapshot it was built from: a value flips the moment the server confirms it, an arrow cycles all the way back to "default", and the answer to the action — including the refusal — is written on a plate under the panel. A form says what it is still missing (an identifier not entered, a name already taken, no zone picked, no scoreboard team to own one) instead of doing nothing when pressed. Panels lay themselves out twice when the first pass changes their height, so a field or a row cannot end up placed against the previous tab's geometry. Where a list runs past its panel, a chevron breathes at that edge — smaller at the top than at the bottom, lit with the same halo the type carries, and given room of its own so it never sits on a row or a tab. It is one filled outline rather than two strokes meeting: a pair of strokes overlaps where it meets, and every translucent pass lays a second coat of alpha there, which reads as a bead stuck on the tip.

    The shop editor takes attachments too (`shop item attach <section> <entry> <attachment>`), against the same compatibility check, and the airdrop and shop screens both carry the picker for it.

14. **Vision Goggles compatibility**: the goggles mod registers its key bindings during client setup, after Forge has already fired `RegisterKeyMappingsEvent`, so its three keys never reach `options.txt` in a form the game reads back - every launch resets them to N, M and V, and the launcher cannot move them off the keys the voice chat and the SecurityCraft cameras already sit on. The pack registers its own three bindings at the proper time (`goggles_toggle` on N, `goggles_mode` on J, `goggles_zoom` on Y), silences the mod's own ones, and sends the mod's own toggle packet when they are pressed, so the server side of the goggles stays untouched.

    The filter itself was being wiped by another mod. SuperbWarfare's client tick calls `turnOffThermalImaging` on every tick the thermal imager is off, and that method shuts the whole vanilla post-processing chain down without asking whose it was, so the goggles' shader lived for exactly one tick and never reached the screen while the HUD and the night vision effect stayed. That call is redirected: a chain belonging to the goggles is left alone, and only a foreign one is shut down. The check is by chain name rather than by reference, so the order the two mods' tick handlers run in stops mattering, and while SuperbWarfare's own thermal imaging is running the pack does not touch the post effect at all.

    The picture is driven from the server rather than from what the client can find in its own curios inventory. Every tick the server reads the equipped goggles - whether they are on, which mode, how much charge is left, whether a zoom module is fitted - and sends that to their owner when it changes. The client keeps the mod's own post-processing chain loaded off that state, restores it when a resource reload or another mod drops it, holds `effectActive` on so a stray F4 cannot switch the visor off, and feeds the shader its `time`, `battery`, `colorFilter` and `focus` uniforms every frame. The mod's own HUD modules are emptied out and the charge and the mode are drawn instead as one more card in the pack's own material, next to the status card in the bottom right: the charge as a large figure with its own bar underneath, the mode set small at the top and swapped by rising out of place rather than by switching, the whole card sliding in and out and pulsing red once the battery runs low. It is placed, tinted and switched off in the interface editor like every other block.

15. **Shared Utilities** (`com.persiki84.shared`): Single source of cross-cutting helpers (`CommandHelper`, `ConfigHelper`, `ModMessage`, `WorldFiles`) plus the client UI layer (`UiTheme`, `UiRender`, `UiGlass`, `UiBackdrop`, `UiSound`, `UiAnim`, `Smooth`, `UiButton`, `UiSlider`). All modules consume these directly; per-module copies are not permitted.

## Conventions

*   **Localization**: All player-facing text is emitted via `Component.translatable` against per-module `assets/<modid>/lang/{en_us,ru_ru}.json`. Raw `Component.literal` with embedded display strings is disallowed. Config-file comments, log records, and Discord Rich Presence are exempt as they bypass the in-game language pipeline.
*   **Render colors**: The palette lives in `UiTheme`; module-specific semantic names alias it in per-module color holders (e.g. `CaptureColors`). One-off render values remain inline.
*   **Accent**: the launcher writes its accent next to the instance and `UiAccent` is the sole holder of it. A colour too dark to read on glass is lifted in OKLab, where lightness is separate from hue and chroma, so a deep red stays red instead of going pink the way a mix toward white takes it. Fills are lifted to a lightness of 0.56 and text to 0.70, since one threshold either bleached the fills or left small type unreadable, and an accent already above its threshold reaches the interface byte for byte as the launcher set it. Saturation travels with lightness rather than staying put: chroma is scaled in the same proportion as the lift, since a colour raised at constant chroma washes out and one lowered at constant chroma thickens, which is what used to leave the dimmed ink looking deeper in hue than the main one when the whole of it should differ by brightness alone. A colour picked by hand in the customization window is lifted the same way, so one hex value gives one colour wherever it was entered, and every row of the colours tab reads back the ink that is actually being drawn rather than the factory constant behind it.
*   **Animation**: Timed values go through `Smooth`/`UiAnim.approach` with the per-frame delta from `UiFrame` — never raw per-frame constants.
*   **Configuration**: Static settings use `ForgeConfigSpec`; dynamic runtime-mutable state (e.g. SellMod price maps) is persisted as JSON.

## Installation and Development

To compile and build the server pack:

```bash
# Clone the repository and navigate to the project directory
cd BattleCraft-mod

# Compile the codebase
./gradlew compileJava

# Build the final JAR
./gradlew build
```

The output JAR will be located under `build/libs/`.

## Map and first-start fixes

Map uploads use batches of at most 30 chunks to stay below Minecraft's serverbound payload limit. Both map sharing interfaces use this limit. Region textures are created when visible and restored from stored chunk colors after eviction, so loading another area no longer blanks previously explored regions.

Loading a client chunk no longer deletes the same chunk from the persistent map. Previously the stale GPU image hid that loss until a region was evicted, producing black holes after fast travel or server-side map loading; reconnecting only appeared to fix it because the server sent the missing chunks again. The normal rolling rescan still refreshes terrain that actually changed. Cancelling a server-side map scan now flushes its last partial batch, so every chunk already processed remains on the client and in the team map.

Operators can middle-click the full map to teleport. The server checks the permission, request rate, coordinate range and world border, then uses the higher of the player's current Y and the target surface: a player below the terrain lands above it, while a player already flying higher keeps that altitude. Capture-point indicators in the HUD use their full team or accent colour; map markers keep their separate subdued treatment.

The vanilla unverified-chat warning toast is filtered by its exact system-toast token. Other system notifications and the underlying chat behaviour are unchanged.

BattleCraft skips Minecraft's accessibility onboarding and opens its own setup or main menu. Font samples fit their card width, and the setup panel scales to fit short windows, including GUI scale 4. Accessibility settings remain available from the game options.

## Interface pass, 12 September 2026

World markers and zone prompts now leave the screen while the player list is held open, and they leave by fading rather than by being dropped from the frame. The key is read from the player's own binding through one shared check (`UiHud.rosterOpen`) instead of a hard-coded Tab, so rebinding the list moves the behaviour with it; the capture HUD, which already hid itself there, was moved onto the same check.

Value pickers carry per-value explanations. A picker looks for `<option key>.hint` and falls back to the row's own hint, so the seven capture modes, the three reward splits and the two cooldown scopes each explain themselves. The hint window treats a changed text on the same row as a departure: it fades the old wording out and brings the new one in after the usual dwell, instead of swapping the words under the cursor.

Search is available on every panel built on the shared manager screen, filtering the open tab and listing matches from the others underneath their tab names. Text rows can now live in the list itself (`FieldRow`), which is what the announcement message uses; fields that draw their own plate are marked as such so the shared field pass does not draw a second one under them.

Announcements from an operator reach a chosen set of players, teams or everyone, as a corner notification, a centre plate, or both.

The search box sits at the left edge of the panel and the back button moved to the right, so the header lines up with the panel it belongs to. Neither field carries an accent underline any more - focus is shown the way every other field in the pack shows it, with a rim and an inner light.

Returning from a sub-panel is animated: the panel leaves by the player's own motion set and the screen behind it plays its entrance again rather than being swapped in whole. Escape still closes the menu outright; only the back button returns.

Announcements carry their own duration, from two to sixty seconds, set in the panel or as an argument of the command, and it governs both the centre plate and the corner notification. The scan card now hides itself once the foreign mod's own hide time passes - that rule lived in the overlay that was taken off the bus, so without it the finished card stayed up for the rest of the session. Notification cards no longer hold a 96-unit floor, and the slot box is measured off the widest card rather than the ceiling, so a short message gets a short card and the editor outline matches what is drawn. Rings are subdivided by a finer arc step, which is what the magnifier in the search box needed to stop reading as a polygon.

Every row of the `/bc` hub now has an explanation - match actions, the status lines, all twenty lobby and stamina settings, and each entry of the manage tab. Until now only the module switches had them, which is why hovering the other tabs looked as though hints were broken.

Version 2026.09.14v6 - built but never played through, so report anything that looks wrong.

## Shop, modifiers and map, 12 September 2026 (second pass)

The shop admin panel gained a Layout tab. It picks the section itself, any of its subsections or any
of its items and moves the chosen one up or down, drops it, or - for an item - moves it between the
subsections of that section. Adding a held item now takes a target subsection instead of always
landing in the section root, and `item id` accepts one too. The same operations exist as commands:
`section order`, `subsection order` and `item order` with `up` or `down`, `subsection move` to another
section, and `item move` to another section or subsection.

An item is looked up by identifier inside a whole section, subsections included, so two items sharing
an identifier made one of them unreachable. New and moved items now take the first identifier free in
the destination section tree, and a subsection carried into another section renames only the items
that would collide.

The shop grid counted one row less than it could fit, because it charged a gap to every row instead of
to the gaps between them. The missing row was still painted - the clipping band covered the whole
panel rather than the tiles - so the last row was visible but never took a click. The band now equals
the tile area, and scrolling moves whole rows: the previous clamp stopped at the last item instead of
the last row, which shifted every tile into a neighbouring column and left the scrollbar thumb short
of the bottom. The thumb is measured in rows as well. Switching a section or a subsection slides the
tiles in from the side the new section lies on, and scrolling no longer replays the entrance
animation. In the sidebar the clipping band started at the panel edge while the rows started below the
scroll hint, which left the spare row above the list standing as a cut plate at the top.

Item modifiers work in percent when the operation multiplies: both multiplying operations take a
share, so the value row switches to percent with the operation and the stored multiplier stays the
same number. Fractional values accept a comma as well as a dot - the numeric keypad on a Russian
layout sends one, and the row used to drop it silently, turning 0,5 into 5. Amounts are formatted
without a locale, and the shop card no longer prints a multiplier as if it were a percentage. The menu
can now write either into the held stack or into the config entry for that item kind, which is what
the commands always could: a modifier written into the stack travels with that one item, a modifier
written into the config reaches every item of the kind, shop purchases included. Modifiers stored in
an item's NBT keep a stable identity derived from the attribute and the slot instead of the position
in the list, which shifted whenever a neighbouring entry was removed.

The client painted map chunks within eight chunks of the player regardless of render distance, so
anything loaded further out stayed black until the player walked over it, and a fast trip left holes
behind. The paint window now follows the effective render distance, capped at the reach the server
accepts, and is swept from the centre outwards with a time budget rather than a fixed count of chunks.
Painted chunks are sent to the team in batches twice a second instead of one packet per chunk. A paint
that comes out empty is no longer stored: it means the chunk had nothing to paint, and keeping it
would have frozen a black square into the map forever, since a known chunk is not painted again.

## Module panels, 12 September 2026 (third pass)

The airdrop panel offered a warning time up to a day while the command takes an hour, so anything
above that was rejected without a word; the row now stops where the command does. Loot entries were
add-and-delete only, and everything else the loot commands can do had to be typed. An Entry tab now
picks a stored entry and edits its count range and chance, moves it up or down the table, duplicates
it, strips the item tags off it or removes it, and the Loot tab can empty the table in one go. The
count rows keep the range valid on their own, so lowering a maximum below the minimum drags the
minimum with it instead of failing. Writing raw NBT into an entry stays a command: the argument is a
compound tag, and a text field that rejects most of what is typed into it is worse than no field.

The quarry panel can set the cooldown of the block in the crosshair, not only the global one, and a
List tab shows the registered blocks with their position, dimension and any custom cooldown; a block that is cooling down shows the time left in that row instead, since the state of the quarry is otherwise readable only in the world. The list
in the snapshot is capped and the panel says how many blocks it did not show, because the snapshot
travels whole on every request and these blocks run into the thousands.

Immortality gained a Players tab: every player online is a row, the switch grants or takes immortality
away, and a granted row carries the seconds left. Granting is refused while the module is off and
turning it off clears the list, so the rows are locked rather than silently doing nothing.

Item modifiers can write a lore line onto the held item and clear its lore. The item chosen on the
Items tab is now a target of its own: the effect and attribute tabs used to act on the held item or on
its kind whatever was selected in the list, so picking an item there changed nothing. Picking one now
switches the target to it, and the target row spells out where the next addition lands.

Selling prices could only be pinned to the held item although the command takes an identifier. A
By id tab takes one, checks it against the item registry before sending anything, and sets the price
or makes the item the currency.

## Capture points, marks and command coverage, 13 September 2026

A capture point can run a console command when it is taken. The command is stored with the point, runs
from the server console at the point's own position, and takes `%point%`, `%team%`, `%x%`, `%y%` and
`%z%`. It is set with `capturepoint setcommand <point> <command>` or from the Bonuses tab of the point
panel, and removed with `clearcommand` or the button next to the field.

The capture reward can be switched off from the panel: its amount accepts zero, which clears the
reward the way `removereward` always did, and the reward and income items are taken from the hand
instead of being typeable only as a command argument. Income, its interval, the owner effect and the
capture command now come from one branch builder, so a final point carries the same set as an ordinary
one - the panel used to send `finalpoint setincome`, a command that did not exist.

The owner of a point can be cleared. `capturepoint clearowner <point>` and `finalpoint clearowner
<point>` release the point and reset its cooldown, and the owner row carries a `none` entry that sends
the same command.

A mark can be taken off the world while staying on the map: the world tag fades out the way every
other tag does and the mark keeps its place on the minimap and the full map. Marks can also be renamed
from the panel, which until now was only possible at creation.

Capture point tags in the world leave with the same animation as base, shop and mark tags when the
player list is held open. The capture HUD dropped out of the frame instead, which read as a defect
next to the tags that faded.

A zone carries a colour row again - eight presets plus the team colour, with a colour set by command
shown as its own entry instead of being reported as the first preset - and `zone edit <id> clearcolor`
puts a zone back onto its team colour. The spawn anchor row checks that the operator stands inside the
zone before sending, because the command refuses otherwise. The shop admin panel can add an item by
identifier instead of only from the hand, and the Layout tab moves a subsection or an item into
another section.

World tags carry a size of their own. The slider sits in the interface tab of the customization
screen, runs from half to one and a half of the stock size and covers the labels of bases, shops,
capture points and operator marks, the range readout beside them and the plain dots of player markers.
It travels with presets and with the config like every other interface dial.

The whole capture HUD leaves with the player list rather than only its tags: the objective bar, the
return card, the point pills and the centre progress card fade out and come back instead of being
dropped from the frame, and the victory banner rides the same fade. A pill that fades out under the
list keeps its place in the set, so it does not come back as a new pill without its owner history.

Panels refresh from the data rather than from the number of rows. A rename, a colour, a captured point
or a command added to a list changes nothing about how many rows a screen has, so screens that
compared counts did not notice: the hub, the point panel, the mark panel and the zone panel now
compare a signature of what they show, the way the shop layout tab already did. Adding or removing a
match command now appears in the list at once, and the command and effect fields of a point follow the
point when its stored value changes elsewhere.

In the `/bc` hub the Require teams switch sent `config requireTeams`, a path that was never
registered, and did nothing; it sends `config set requireTeams` now. The console commands run at match
start, at match stop and on surrender have a tab of their own: every entry is a row that removes
itself, and each of the three lists has a field and an Add row. Clearing the late-join grace has a row
of its own rather than only appearing as an unmet checklist item, game rules can be reset from the
rules panel, and a team can be created under any name instead of the four suggested ones. The build
config check - snapshot, recheck, clear and forgetting a single path - has a panel instead of living
only in chat.

## Shop stock, map labels, point roles and the IFF device, 14 September 2026

A shop item chooses whose stock a purchase spends. Shared keeps one count for the whole server, the
way it always worked; team gives every team its own count and its own restock timer; personal gives
every player theirs. A pickaxe limited to one every thirty seconds no longer queues the whole team
behind one man, and nothing has to be left unlimited to avoid it. The setting is a row on the Stock
tab of the shop panel and the command `shop item scope <section> <item> shared|team|player`. Changing
the scope returns everyone to a full stock, because a personal remainder cannot be handed to a team.
A purchase from a personal or team stock is now sent back only to the people it concerns instead of
the whole catalogue going out to everybody.

The map carries labels: text without a plate, without a dot, glowing in its own colour. The middle
mouse button opens a menu of actions on the point it was pressed at, so teleport has company instead
of being the only thing that button does: teleport here, a new label, and on an existing label - edit
the text, add a line, drop the last line, change the colour and delete it. Lines are added up to six;
the first line is the caption the mark panel already edits. An operator moves a label by double
clicking it and dragging; a single click keeps placing a personal marker as before. Hovering a label
raises a soft aura in its colour, an armed label breathes, and both the action menu and the text box
arrive with an animation rather than appearing whole. Labels obey the same team visibility as marks,
so a line can be shown to one team and hidden from the rest, and they sit in the mark panel with a
kind row and the line list.



The label text box is a real text field now, the same one every other field in the pack is drawn
with: the caret glides to its new place and stretches on the way, blinking waits while you type,
selection, arrows, Home and End, Ctrl+A, copy, cut and paste all work, a click puts the caret under
the pointer, and the well lights its accent rim while focused. The box also leaves with an animation
instead of vanishing: it sinks, shrinks slightly and fades together with its text, on Enter, on
Escape and on a click outside it. The action menu leaves the same way it arrives: its rows fold back
up in reverse order, bottom first, while the panel sinks and fades. The dimmed clear glass preset now darkens what shows through it to
0.55 instead of 0.72.

A capture point is required or optional. The final point opens once one team holds every required
point; an optional one is taken for income, bonuses or a command and nobody waits for it. If a map
carries no required points at all, the final one is open from the start - there is nothing to fulfil.
A point can also be hidden from the HUD while staying on the map: it drops out of the objective bar
and out of the world tags but is captured as usual. Both are rows on the point tab and the commands
`setrequired` and `sethud` of either root. A new switch decides whether the final point belongs to the
team that opened it: with it on, the side that collected every required point cannot have its win
taken by a rival who walks onto the final point it just unlocked.

While a match runs every player carries the SuperbWarfare IFF device in its Curios slot. It cannot be
dropped, cannot be taken out of the slot - anything found in the inventory goes back within a second -
and it is removed when the match ends or the rule is turned off. The rule lives with the other combat
rules; without SuperbWarfare or Curios on the server the row says so instead of pretending to work,
and nothing is issued.

The vanilla `/clear` walks the inventory and the crafting grid only, so anything worn in a Curios slot
survived it. It now clears those slots too, with the same count and the same `maxCount` limit, and
with a count-only run when the limit is zero.

A capture point holds a list of commands, not one. Every command is a row of the Bonuses tab showing
its full text with a Remove button of its own, the field below only adds a new one, and a point takes
up to eight. `addcommand` and `removecommand <n>` join `setcommand`, which still replaces the whole
list the way it always did, and a point saved with the old single command keeps it as the first line.

Map labels carry their own size. It does not follow the map zoom - a label reads the same at any
scale - and it is changed either by the Size row of the mark panel, by `mark edit <id> scale <percent>`,
or with the mouse the way the HUD editor works: arm the label with a double click and drag the corner
handle that appears. The action menu on a label also sets who sees it - everyone, or a chosen set of
teams - and the palette gained black.

An operator now receives every mark, including those hidden from their own team. Without that a label
hidden from the operator's team vanished from their own map and could no longer be moved or restored.

The shop has a showcase editor. The Layout tab opens the shop the way a player sees it, on the whole
catalogue rather than the part one team is offered: tiles are dragged to reorder and the neighbours
glide out of the way, the buy button becomes a remove button, and the item model spins and zooms as
usual. A drop sends one command for the final position instead of a run of single steps.

Switching a value with the arrows animates again. The animation was always there, but every edit
rebuilt the screen and replaced the row with a fresh one whose animation had already finished - the
better the panel updater got, the more it looked like nothing moved. A row now hands its animation to
its replacement. Deleting no longer throws the selection back to the top of the list either: it steps
to the neighbour, so removing several things in a row does not mean scrolling back every time.

Everything on the full map keeps its size relative to the map rather than to the screen. A marker of a
fixed screen size looks smaller against terrain that grew under a zoom and bloated over terrain that
shrank, which reads as the marker adjusting itself. Bases, shops, player and team markers, capture
points, the player arrow, every caption and the labels now follow the zoom, clamped at both ends so
nothing disappears at the lowest zoom or floods the screen at the highest. The minimap is untouched:
its zoom is a setting rather than a gesture.

The showcase editor can look through any team's eyes. Sections, subsections and items are restricted
per team, so the header carries a button that switches the whole showcase between the full catalogue
and what one chosen team is actually offered. The editor also stays open outside a shop zone - it is
opened from the panel, and leaving the zone used to close it in the same tick.

Markers follow the zoom along a square root rather than in direct proportion, with a floor: direct
proportion ate a marker down to a dot once the map was zoomed out.

A tile now lifts when it is picked up and settles when it is dropped, and it settles from where it was
let go rather than flying back from the slot it started in - its place follows the cursor for the whole
drag. The editor's team button no longer flickers: the screen kept rebuilding every tick because the
edit branch skipped the snapshot the tick compares against.

A plate that leaves by shrinking now shrinks its contents with it. The capture pills narrowed while
the name inside them stayed at full size and only faded, which read as a caption left behind by its
button; the name and its dot are scaled by the same factor, anchored where the plate itself grows
from. The range chip of a world tag grows the same way instead of appearing at full size in a
half-opened slot.

## Points key and the keyboard shuffle, 14 September 2026 (second pass)

The capture HUD has a key of its own. A tap on it hides the points and a second tap brings them back;
holding it inverts whatever the tap left behind for as long as it is held, so a player who keeps the
points on can clear them for a glance and a player who keeps them off can check them without losing
the clean screen. Two hundred milliseconds separate a tap from a hold. The state survives a restart,
it lives in the interface config next to the world tag size, and the binding is a row on the interface
tab of the customization screen as well as a line in the launcher's control list.

Nothing new was needed for the animation: the key feeds the same flag the player list already drives,
so the point tags, the objective bar and the pills fade out and come back exactly as they do under the
list, in both directions. The key stops short of what the player needs while it is happening: the
return card, his own capture progress and the victory banner still leave only with the player list,
because a screen cleaned up for good would otherwise cost him the round.

The keyboard was shuffled to free a letter for the fire selector. The map moved off `J` onto `M` and
the goggles mode switch took `J` in its place; the TACZ fire selector and the SuperbWarfare fire mode
both sit on `H`, which also ends the collision between the SuperbWarfare fire mode and the goggles
toggle on `N`; weapon inspection moved onto the freed `G`, and the new points key defaults to `I`.
The pack's own defaults were moved with them, so a fresh install and the launcher's recommended
layout agree.

## Vanilla screens through mixins, the modifier field and HUD point tags, 15 September 2026

The pause screen, the inventory, the creative inventory and every vanilla container screen used to be
replaced on open: the game built its own screen, the pack threw it away and built a subclass of it
that differed by one painted background. The creative inventory paid for that twice over, because its
constructor rebuilds every creative tab and reassigns the player's open menu, and both happened on
every open. Those eleven subclasses are gone. A single mixin marks the vanilla classes as screens that
take the pack's veil, and the background mixin that was already in place paints them, so nothing is
built a second time and a modded screen that extends a vanilla container keeps being itself instead of
being swapped for a plain chest. The title screen and the world and server browsers are still
substituted on open, because they are different screens rather than restyled ones.

Changing the language no longer drops the buttons back to their vanilla look. The resource reload
overlay draws the screen underneath it by calling `render` directly, which skips the Forge hook the
pack listens on, so for the fade in and the fade out the screen was painted with no dressing at all
and snapped back once the reload finished. The call is now routed through the hook like every other
frame.

The item modifier value is a single fractional field again, in attribute units, with five decimals, so
`0.00005` can be entered for something as fine as movement speed. It no longer changes its unit when
the operation changes - that swap silently reinterpreted a number already typed. The displayed value
drops its trailing zeros, and it is formatted from a double rather than a float, which at five decimals
is the difference between what is shown and what is stored.

That field was losing what was typed into it, which is the real reason a value set in the panel did not
match the one a command produced. A module panel rebuilds itself whenever a new snapshot arrives from
the server, on a timer, and the rebuild replaces the row together with the half-typed number; the panel
now holds the rebuild while a row is being typed into, the way the manager screens already did. A
number also commits when the row loses focus instead of only on Enter, so typing a value and clicking
Add sends the value that was typed.

An item's own modifier now overrides the configured one for the same attribute instead of adding to it.
An item set up first with a command, which writes the config for the item kind, and then from the panel,
which by default writes the held stack, was carrying both and applying twice the value.

The modifier submodule had a set of problems behind the screen. Its config is a common config, which
on a dedicated server exists only on the server, so the client read its own empty copy and an item's
tooltip showed none of the configured attributes while the server applied them; the client now uses
the entries the server syncs, and the host of an integrated server keeps reading the config, which is
the truth there. That sync was only sent on login and on a dimension change, so a modifier added with
a command did not reach a shop card or a tooltip until the player relogged; every `/ie` change now
pushes it. The attribute cache was a plain map rebuilt in place while the render thread and the server
thread both walked it, and it is now assembled whole and published at once. Nothing reset the caches
when the config file was edited or reloaded from disk, and a config event does that now. Reading the
config before it is loaded threw instead of answering, which is reachable from another mod asking for
item attributes during start-up.

A debuff left over after the item was taken off dropped to level one for the rest of its linger,
because the linger timer kept the duration and not the level. Instantaneous effects were handed out
every half second, which turned instant health into an endless supply and instant damage into a death
that could not be lifted; they are skipped. The warm-up counter grew without a ceiling for as long as
the item was worn. A lore line was assembled as JSON by hand, so a backslash or a quote in the text
produced a tag the game could not read, and clearing the lore left an empty `display` tag that stopped
the item from stacking with a plain one. An item whose registry key is missing no longer drops the
command with a null pointer, and an empty hand now says so instead of answering with silence.

A hint window follows the cursor, and the text inside it was drawn at whatever fraction of a pixel the
window happened to sit on, so moving the mouse slowly along a row made the letters shimmer. The window
and each line of it now land on whole screen pixels.

A capture point tag in the HUD collapses to its dot when the crosshair is not on it and unfolds only
inside its radius. Until now the full plate stayed up, took its place in the shared tag stack, pushed
its neighbours around and covered the view behind it.

An attribute could stay on a player for the rest of the session, item or no item. Minecraft reconciles
an item's attribute modifiers only when the stack in a slot changes, and editing the config for an item
kind does not change the stack, so a removed entry went on being applied - and the next reconciliation
computed the modifiers from the new config, found nothing to take away, and left it there for good.
Every `/ie` change now strips the pack's own modifiers off every online player by name, not by a
recomputed identity, and hands out what the current configuration actually says.

The identity of a modifier now carries the slot it is applied in as well as the slot it was written
for. An entry written for any slot, on an item held in both hands, produced one identity twice, and a
second application of the same identity is an error in vanilla.

An item modified in hand did not appear in the Items tab at all, because that list is built from the
config for item kinds while the in-hand target writes the stack's own tag. The held item is listed
there now when it carries its own modifiers, and picking it shows them with their slots and takes them
off one by one.

The attribute tab gained a line showing what the item will actually get, because the same number means
very different things per operation: movement speed is 0.1 at base, so Add 0.05 is +50% while Multiply
base 0.05 is +5%.

A listed modifier now says how its number is applied, not only how big it is: flat, of the base, or of
the total, with the slot it was written for beside the attribute name. A listed effect says whether it
is a buff or a debuff next to its level. The same number means different things per operation, and the
list gave no way to tell which one an entry had been written with.

Version 2026.09.15v5 - built but not played through; the menus, the language switch, the modifier
panel, the hints and the point tags all want a look in game.

A base or shop tag in the HUD now behaves like a capture point tag: outside the crosshair radius it
collapses to its dot, leaves the shared tag stack and stops pushing its neighbours around. Only the
point tags had learned that; the zone tags stayed up at full size and kept covering the view. The dot
an unaimed tag leaves behind is a little less transparent than it was, so it stays easy to pick out.

A player marker is drawn in the interface accent colour everywhere - in the world, on the minimap and
on the full map. A team marker used to take the colour of the team that placed it and a personal one a
fixed cyan, although every marker a client is sent is either its own or an ally's.

Version 2026.09.15v6 - built but not played through; the zone tags and the marker colour want a look
in game.

A world tag no longer vanishes the moment it passes its range limit: the range decides how present the
tag is, so walking away fades it out and walking back fades it in. Until now the marker was dropped
from the frame outright, which read as a blink.

How far each kind of world tag is shown is a server setting now, 1500 blocks by default for all of
them: capture points, bases and shops, map marks and player markers. `/bc markers` opens the Markers
tab of the game rules screen, `/bc markers range <kind> <blocks>` and `/bc markers list` do the same
from chat, `/bc markers reset` gives every kind its default back. Values live in
`config/battlecraft-markers.json` and reach every client the way the game rules do. Shop tags used to
stop at 260 blocks and map marks reached 2000; both follow the setting now.

A player marker and a teammate's position carried no world of their own, so a ping placed in the nether
was drawn in the overworld at the same coordinates - in the world, on the minimap and on the full map.
Both now travel with the dimension they were made in and are skipped elsewhere.

A zone tag whose zone had been removed could outlive it: the pruning ran only when the number of known
tags exceeded the number of zones plus marks, and removing a zone while adding a mark kept that count
equal. Marker states of players who left are dropped as well instead of being kept for the session.

Version 2026.09.15v7 - built but not played through; the marker ranges, the fade at the limit and the
dimension filter want a look in game.

Marker range is settable per object now, not only per kind: a capture point, a zone and a map mark each
carry their own limit, and zero means the kind default from the game rules. Rows sit next to the other
settings of that object - `Tag range` in the point, zone and mark screens - and the commands are
`/bc point setmarkerrange "<name>" <blocks>` (the final point root takes it too),
`/bc zone edit <id> markerrange <blocks>` and `/bc mark edit <id> markerrange <blocks>`.

A zone belongs to a world now. Until today a zone was a box of coordinates with no dimension at all, so
a base protected its coordinates in the nether too, its tag was drawn there, and it sat on the minimap
whichever world the player was in. A zone remembers the world it was created in, `here` re-binds it, and
every rule check, tag and map now asks the zone about the world it is being asked from. Zones written
before this build have no world in the file; they are adopted into the main world the first time the
server reads them, which is where they were made. Respawn into a team base now also crosses to the
base's world instead of using the player's current one.

`/bc markers` opens the game rules screen on its Markers tab instead of the first one. A menu opened by
a command can now name the tab it wants.

Version 2026.09.19 - built but not played through; the per-object ranges, the zone world and the tab a
command opens want a look in game.

## Quarry scene, 23 September 2026

The spin inside a cooling hole used to jump back now and then. The angle was accumulated per cell and
wrapped at a full turn, but the ring took a fraction of it, so every wrap snapped the ring back by a
third of a turn; a cell dropped from the field snapshot and sent again also started from zero. Every
angle and every wave is now taken from one clock looped at four minutes, each with a whole number of
turns per loop, so nothing jumps at the wrap. The lighting of the orb now turns with the orb instead of
staying where the mesh started.

The scene is quieter. The hexagonal grid on the walls and the shards on a break are gone: the walls
carry a soft edge light and a level of light that rises with the cooldown, the ring is thin with a
faint track, the orb breathes instead of flickering, and a refusal eases to red and back instead of
switching. Colours are lifted slightly towards white.

A hole stays a hole until the server says the ore is back. The client used to trust its own clock and
showed the ore for a moment before the server tick restored it.

Quarry plates appear within five blocks instead of fourteen and twenty-six, and only for a cell in
plain sight: a ray from the camera through the blocks in between must reach it. Before this a plate was
drawn over ore behind a wall.

Fixes on the server: the time left is rounded up, so a hole no longer reads "0 seconds" while it is
still cooling; mining a node wears the tool and adds hunger, where the cancelled break used to leave
the pickaxe untouched forever; the quarry now listens to the break after the lobby, zone and point
guards, so a protected capture point protects its ore as well; the field is collected from the
player outwards, so the count cap cuts far cells instead of near ones; break and restore pulses reach
the same 48 blocks as the field instead of 64.

Version 2026.09.23 - built but not played through; the new look of the scene, the plate range and the
line-of-sight check want a look in game.

## Tags that step aside, and damage numbers, 23 September 2026 (v2)

A world tag exists to lead you somewhere, so once you are there it gets out of the way. Standing inside a base or a shop fades that zone's tag from the HUD, standing inside a capture point fades the point's tag, and an operator mark can be given a hide zone of its own: a radius around the mark, circle or square, and optionally a height above and below it. The minimap and the full map keep showing all of them, and the objective bar is not touched. For zones and points this is on by default and can be switched off per object (`zone edit <id> hideinside <bool>`, `capturepoint sethideinside "<point>" <bool>` and the same under `finalpoint`); a mark has no hide zone until one is set (`mark edit <id> hidezone radius|shape|height|off`). Every one of these is also a row in its manager screen.

Damage numbers no longer go through the vanilla particle engine and vanilla world text. The server collects every hit a player lands during a tick, adds up the hits on the same target, and sends one packet per player at the end of the tick; the client projects each number onto the screen with the same camera matrices the world tags use and draws it with the pack's own glyph pipeline under the crosshair. The number pops on every new hit, drifts up and fades, and shrinks with distance. What counted as a critical used to be any hit above ten points; now it is a vanilla critical, taken from the final result of `CriticalHitEvent`, or a headshot reported by TACZ. Damage is read at the lowest priority, so a hit that another handler cancels or reduces is shown as it actually landed, and hurting yourself no longer shows a number. In the customization window the Interface tab has a Damage numbers group: on or off, stacking hits into one number, size, how long a number stays, and the two colours, which follow the accent until you pick your own.

Fixed along the way: `mark tp` and `zone tp` now move you into the world the mark or zone belongs to instead of the same coordinates in whatever world you stand in; a player who changes team gets the marks and the shop of the new team right away instead of after reconnecting; the shop catalog request is rate-limited on the server; removing a line from a map label rebuilds the mark screen; the zones, capture points and damage channels now carry a new protocol version, so a client with an older jar is turned away at login instead of failing on the first packet it cannot read.

Settings that sat under someone else's heading are back where they belong. The island on/off and music switches showed up at the bottom of the Damage numbers group; they now open the Island group. The reset buttons of the Glass and Colours tabs sat under the last group of each tab and now have a Reset heading of their own, as the presets tab and the rules screen already did. In the match settings "Teams needed" was listed after the stamina group, so the Teams heading appeared twice and "Require teams to start" ended up under Lobby point; each group is now built from its own settings, and the switch sits right under "Teams needed".

Scrolling no longer stutters as it settles. Rows kept their position in whole interface units, and at the usual interface scale one unit is two to four screen pixels, so the last part of the glide, where a row moves by a fraction of a unit per frame, came out as a few late jumps of a whole unit. Rows, headings, list buttons and world cards now draw at the exact fractional position; clicks and hover still use the whole one.

## A mark's hide zone can be drawn, 23 September 2026 (v3)

The hide zone of an operator mark can now be shown in the world the same way bases and capture points are: a translucent wall with a ring laid on the ground, running on the same shader. It is off by default and only exists while the zone has a radius. `mark edit <id> hidezone show <bool>` turns it on, `mark edit <id> hidezone color <value>` paints it with a colour of its own and `mark edit <id> hidezone color mark` makes it follow the mark's colour again, which is also the default; the colour argument suggests the mark palette. In the mark manager these are two rows under the zone height, and the colour row appears once the zone is shown. The zone is seen by exactly the teams that see the mark, and unlike bases it is drawn outside the match too, because an operator turned it on on purpose. A zone that covers the whole column gets a wall eight blocks high over the mark, sitting on the terrain below.

Fixed along the way: the name of a capture point could match the id of a zone, and since the wall mesh and the colour fade were cached by name, the two would rebuild each other's mesh every frame; a regular and a final point with the same name had the same problem. Removing a zone no longer drops the drawn volume of a capture point that happens to share its name. The frustum check no longer allocates a bounding box per zone per frame, and the tick that gathers visible zones no longer allocates a list and a lambda per point. The zones channel moves to protocol version 3, since the mark packet carries two new fields.

## One palette for every colour, fading volumes and gliding selection, 23 September 2026

Every colour you can pick now opens the palette window from the customization screen, with its
entrance, burn and drag: the colour of a mark and of its hide zone in the mark manager, the colour of a
zone in the zone manager, and the colour of a map label from its action menu. The rows used to step
through a short list of names with arrows, never showed the colour itself and could not reach anything
outside the list. The row now shows a swatch and the hex value, and the palette's reset button returns
the zone to its team colour, the hide zone to the mark's colour and a mark to the default. Colours that
live on the server have no alpha slider, and dragging across the field sends one command when the
mouse is released rather than one per frame.

Zone walls and rings no longer pop in and out. A base, shop, capture point or mark volume that enters
the visible set (match start, a team change, chunks loading, coming within range) fades in over 0.7 s,
and one that leaves it fades out from where it was last drawn. The wall no longer cuts off at 64 blocks
but fades out over the last 14. Quarry cells that arrive with a new snapshot, because a neighbour was
mined or you walked up to the field, fade in the same way; the burst of a break is not delayed.

Picking a world or a server is animated. The accent mark slides from the old card to the new one,
stretching on the way, and follows its card exactly while the list scrolls; the lift of the glass and
the title tone of the chosen card ease in with a spring, and the preview column fades and rises into
the new selection. A search that rebuilds the list keeps the selection settled instead of replaying it
on every letter. Vanilla lists that remain in the menus (languages, resource packs, the mod list) no
longer draw the white selection frame: an accent plate glides to the chosen row.

Fixed along the way: black was not a possible zone colour, because zero marks "team colour" and black
without alpha is zero; a colour without alpha sent by command made a map label invisible. Colours of
marks, hide zones and zones are now stored opaque on the server, and zero still means team colour or
mark colour.

## Loot caches and the loot editor, 24 September 2026

Any container in the world (chest, double chest, barrel, furnace, dispenser, shulker box) can become
a **loot cache**: look at it and press "Container under the crosshair" in the airdrop panel, or run
`/airdrop cache add <pos> [table]`. A cache takes its loot from a named table, is filled when a match
starts, and can refill on its own - every N seconds, or N seconds after it was emptied. When the
match ends it is emptied, and outside a match players cannot open it, so last match loot never waits
in the lobby. Both are switches under the Caches tab.

*   **Look.** A cache is marked by a quiet shader scene: a thin frame hugging the real block shape
    (a double chest gets one frame for both halves), a light running along its edges, a soft pool of
    light on the floor, a ring counting down to the next refill once it is empty, and one wave when it
    fills. The colour is its tier - common, rare, epic, legendary; a hidden cache has no glow and is
    never sent to players. The scene is depth tested and only caches within 48 blocks reach the
    client, so it shows nothing the eye could not see.
*   **Protection.** Only an operator in creative can break a cache, which also removes it from the list;
    explosions skip it, and hoppers cannot be placed under it.
*   **Filling** happens when the cache's chunk is loaded, not for the whole list at match start.

**Loot tables** now have rules: a minimum and a maximum number of entries per fill. Entries are rolled
in random order, guaranteed ones (100 %) survive the cap first, and a fill that comes up short is
topped up by chance weight. Stacks larger than the item allows are split, and an item missing from
the pack is skipped instead of taking a slot. Tables are written as UTF-8 through a temporary file,
old array-only files still load, and one broken entry no longer loses the whole table.

**Airdrop fixes.** Command and config ranges are now one set, so a value typed into the panel is no
longer reset by Forge on the next config read. Setting a center turns off "center at world spawn",
which silently overrode it. The fall time is the time the crate actually falls (it was doubled). A drop
keeps its chunk loaded while it lives, so it lands and despawns far from players; its map marker is set
on change instead of every tick and stays until the crate is looted. Timers run on game time, a crate
whose ground was broken falls again, the window closes when you walk away or the crate disappears, and
number keys can no longer put items into it. New switches: auto drop only during a match, remove
drops when the match ends, announce coordinates or leave only the smoke, pick the loot table.

## Attachment bench and editor fixes, 24 September 2026 (hotfix)

*   **Attachment bench.** Attachments for loot guns and shop guns are edited on one screen: the gun
    list on the left, the gun turning in 3D with its stats in the middle, slots as cards on the right
    and the fitting attachments as tiles with icons; hovering a tile shows what it gives. SuperbWarfare
    levels read "Level N" instead of a dot, and they no longer show a missing texture.
*   **Loot editor.** Chance, counts and entry rules are typed numbers instead of sliders, tiles start at
    the left edge, the table settings live in the right panel when nothing is selected, the test roll
    fades out with its text and items, and the inventory no longer slides in after scrolling All items.
    A new table stays selected while the server confirms it, deleting one selects its neighbour.
*   **Buttons everywhere** now ease between enabled and disabled and swap their label with a short
    lift instead of changing in one frame.
*   **Caches.** A chest can no longer be placed next to a single-chest cache to merge into it.

## Picking items by sight, 24 September 2026 (v3)

*   **No more "take from hand".** Kill reward, capture point reward and income, sell prices and
    currency, new shop items and the item to configure in modifiers all open one picker: your
    inventory or every item with search, a 3D preview, the amount typed as a number, double click to
    pick. Items taken from the inventory keep all their tags (the server copies them from the slot).
*   **Attachments show on the gun.** SuperbWarfare draws attachments from the item in your hand, so
    the preview now holds the previewed gun for the frame it is drawn.
*   The attachment bench scrolls smoothly, and a pressed menu row no longer nudges its value sideways.

## Sharper artwork and Discord picture on the island, 24 September 2026

The cover and the Discord picture used to reach the screen through the game's plain dynamic texture, which is uploaded with nearest filtering and no mipmaps. A 300 pixel cover drawn at sixty or eighty physical pixels was therefore reduced by throwing pixels away: the artwork shimmered, fine detail broke into noise and the rounded corners came out stepped. Both pictures are now prepared off the render thread into a proper mip chain: the squared picture is reduced by area averaging to a power of two no larger than 256, its corners are rounded at that size, and it is halved down to a single pixel with alpha-weighted averaging, so a transparent corner never darkens the colour next to it. The texture is sampled with trilinear filtering, which keeps the picture clean at every size it passes through between the pill and the card, and through the turn between two covers as well. The picture is also laid on the physical pixel grid at fractional coordinates rather than in whole interface units, so it no longer jumps two to four screen pixels at a time while the island grows around it.

The Discord picture is now requested at 256 pixels instead of 128. The cached copy carries its size in its name, so an old low-resolution file is not reused, and older copies are removed once the new one is written. The download checks the server's answer and refuses a truncated body, the cache is written through a temporary file and a cached file that no longer decodes is thrown away and fetched again - a broken write used to leave the island without a picture for good. The identity and picture hash read from the local Discord pipe are checked for shape before they go into a web address or a file name. The handshake is retried every thirty seconds until it succeeds, so starting Discord after the game, or a network that is not up yet, no longer leaves the skin head in place until the next launch.

## Scrolling text that dissolves at the edge, 24 September 2026

A label too long for its box - a tile name, a picker value, the track and the artist on the island - no longer seems to be made by the wall it slides past. The text shader masks every pixel against the edges of the box: a letter nearing the edge first darkens toward a deep shade of the accent and then fades out, so the line dissolves the way it does on iOS instead of being sliced glyph by glyph. The edges sit a little outside the box, so the first letter of a resting line is whole, and the band only exists on the side where text is hidden: it grows three times faster than the line moves, so the shade is there from the first frame of motion and stays until the line has fully arrived. The line moves at nine units a second with a pause at each end, starts from its beginning whenever it appears instead of joining a clock already halfway through the run, and is drawn off the pixel grid, so the slow end of the run glides instead of stepping. The island shares the same mechanism.

## Menus stay on the player's own screen, 24 September 2026

The open menu is no longer shown to anyone else. The glass window in front of the player's chest, the pose that held it, the live frame of the screen sent to teammates and everything behind them - the presence and frame packets, the server maps that rebroadcast them, the `menu_window` shader and the player model mixin - are gone. Nothing about an open screen leaves the client any more. The channel protocol moves from 3 to 4, so a client from before this change is turned away by a server after it rather than trading packets under the wrong numbers.

## Fixes from the code review, 24 September 2026

- A buff effect on a capture point is checked when it is set and read safely every tick, so a mistyped effect no longer crashes the server on every start.
- Commands that later run at operator level 4 (`/bc` start, stop and surrender commands, capture and final point commands) can only be added at level 4.
- A map marker no longer generates a chunk: its height comes from a loaded chunk or from the player.
- A final point keeps its buff, income and capture commands across a restart.
- A surrender vote counts only teammates who are online; a vote leaves with the player who cast it, and the winner is the team with the most players online.
- Immortality after respawn ends as soon as the protected player attacks, and void damage and `/kill` get through it.
- The sale currency cannot be sold, and an item with a sell price cannot become the currency. The guard is switched by `/sell currencyguard` or in the sell menu, and is on by default.
- Killing yourself pays no kill reward.
- Only a living teammate who is not spectating can revive, and a knocked player deals no damage.
- A contested final point is not handed to a team that may not take it.
- A zone that forbids building also stops buckets, flint and steel and fire charges.
- Combat timer settings live in `combattimer-common.toml` and survive a restart.
- The server no longer accepts map chunks from clients, and team maps are written atomically.
- A match session no longer restores a stored inventory on reconnect, which could duplicate items dropped by a combat-logout death; the IP lock is switched by `ipLock` in `battlecraft.json`.
- `/knockdown config` values are held to the ranges of the config.
- Menu text fields accept up to 256 characters instead of 32, a shop note is limited to 160 on both sides, and a menu command longer than 256 characters is refused with a message instead of dropping the connection.
- The low-health tint is laid over the card dimming instead of being replaced by black.
- Backspace no longer steps back on the setup screen; Escape does.

## Motion that survives an update, 24 September 2026

A menu rebuilds its rows whenever the server sends new data, and every row used to start over: a switch knob jumped to its end, a rolling number stopped, a held arrow stopped repeating after the first answer, the whole list slid in again and the hover sound played twice. Rows and buttons now hand their state to the rows that replace them - hover, press, the entrance, the knob, the slider fill, the rolling number, a held arrow, a pending value and a colour swatch mid-blend - on every glass screen, not only the module panels, so a selected entry in a side list fades instead of switching in one frame. Nothing is handed across tabs or between rows that share a label.

- A row that moves because a neighbour was added, removed or filtered out glides from its old slot to the new one.
- The value of an action row, the on and off word of a switch and the key in a key row slide and cross-fade when they change; a value that changes faster than the fade, such as a live counter, is set at once.
- A key row lights up and back down while it waits for a key instead of switching.
- Team selection, the full map and the minimap settings open and close like every other menu. On the team screen a player fades in or out of a column and the rest glide to close the gap, the ready mark and its word cross-fade, the joined column warms up, and the status line cross-fades as it counts down. The settings notice fades in and out, and a server reply shows inside all three screens.

## A config guard that lets the pack in, 24 September 2026

The config guard turned away players whose pack was untouched. The baseline took every file in `config/` off the operator's client, so it held files that differ on every machine or change by themselves: the voice chat device, volumes and the username cache that grows with every server visited, Embeddium and Distant Horizons graphics, loader and performance settings, and the pack's own module configs - knockdown, kill reward, item modifiers, combat timer and the airdrop loot tables - which singleplayer commands rewrite. Only `battlecraft*` and `sellmod.json` were left out.

- The baseline now leaves out voice chat, graphics and performance settings, caches, backups, temporary and hidden files, and every file of the mods inside this jar, found from the mod list rather than a fixed name. A baseline saved before this change drops those files as it loads, so it needs no retaking.
- A file the joining client does not have is not a mismatch: a mod regenerates its own config on start, so a missing file only means a mod the operator has and the player does not.
- An operator is never turned away. An operator whose files differ is told which ones and how to retake or trim the baseline, so the guard cannot lock out the one person who can fix it.

## Map uploads, the disconnect loop, the visualiser level and local players, 24 September 2026 (v5)

- The island follows local and system players: the Windows Media Player app, Store apps and Telegram are traced to their own process, so the bars no longer pick up the whole machine for them; players without a Windows session (VLC, PotPlayer, MPC, Winamp, the old Windows Media Player, Telegram) are heard directly and show the track from their window title; and a paused Spotify or browser session no longer holds the island while such a player is playing. A track without artwork shows the avatar instead of the previous track's cover or an empty frame, and artwork the game could not decode is re-encoded by the bridge first. A track without a timeline, as Telegram sends them, counts its own time and shows the artist beside it rather than 0:00 / 0:00.
- The visualiser lag is roughly halved: the bridge sends bands from its capture thread every 10 ms instead of every 15 ms with pauses of up to 125 ms, and bars reach a fresh level in 40 ms up and 60 ms down instead of a full read later, with hits answered at once.

- The island visualiser stops following the player's volume slider again. Build 24.09.26v4 dropped the level normalisation to copy the iPhone's absolute curve, but on a computer the captured stream already carries the player's own volume, so at a third of it the bars nearly vanished. The level is now referred to a track at full digital volume before the iPhone curve is applied, and the colours, bands and motion stay as they were.

- The client no longer sends the map chunks it paints to the server. Build 24.09.26v4 made that packet server-to-client only while the client kept sending it, so a player in a team was dropped with "Illegal packet received" a few seconds after joining, singleplayer included. Team maps are filled by the server's own scan, as before.
- The world and server lists return to the screen the vanilla list would have returned to, not to whatever screen opened them. After a disconnect the server list went back to the disconnect screen, which opened the server list again, with no way out to the title screen.

## Fades and quiet passages on the visualiser, 24 September 2026

- The level reference works like a compressor, up in two seconds and down over eight, so a song's fade-out, a quiet opening and a breakdown show as lower bars, a riser as growing ones, and a drop as taller bars that keep moving; the top of the range is eased rather than cut. Turning the player down hard now takes about ten seconds to even out.

## One editor per section, 26 September 2026

The shop, the airdrop and the buyback each open as one editor instead of a panel of tabs, where every tab held one property of every item. The layout is the same in all three: what you edit on the left, how it looks in the middle, and every property of the chosen thing on the right, top to bottom.

- **Shop.** Sections and their parts form a tree on the left. Drag a section or a part to reorder it, or drop a part onto another section to move it there. The middle shows the chosen section or part the way a player sees it: drag a tile to reorder, drop a tile onto a section or a part on the left to move the item there. A tile opens its turntable preview, price, pieces per purchase, stock, restock time, stock scope, note, which teams see it, attachments, a copy and deletion in one column; empty space opens the section's own name, visibility and parts. Add turns the right column into a shelf with the inventory and every item in the pack: drag an item to the spot it should take, the neighbours make room for it, or double-click it; the new item is selected and lights up. New section creates `section_N` and puts the cursor in its name. Seen by dims and marks what a team does not see, and In game opens the real shop the way a player of that team sees it, with Esc bringing you back.
- **Airdrop.** Drop settings, caches and loot tables live in one editor. Caches are tiles of their real container, with the table, look, refill rule, fill, empty, teleport and removal on the right, and Cache at cursor turns the chest you look at into a cache and selects it. Loot tables keep the loot editor: tiles, drag to reorder, the shelf, the test roll and the real chance of every entry, plus a switch that makes a table the airdrop's.
- **Buyback.** Prices are item tiles with the price on the plate; drag an item in to price it, and the currency page takes a new currency the same way. A price is at least 1 now: zero bought items for nothing.
- Numbers are typed or stepped and go to the server after a short pause, deleting a table, a section, a cache or an item asks for a second press, Delete removes the chosen tile, Enter closes a text field.
- New commands behind the editor: `shop section rename`, `shop subsection rename`, `shop section|subsection order ... to <position>`, `shop item count` and `shop item copy`. Creating a section or a part under a name that already exists is refused; it used to wipe the old one with every item in it.

## Holes closed, 26 September 2026

**Economy**
- Shop stock and restock timers reset at every match start: a team that bought a limited item out in one match started the next with an empty shelf while the other team had a full one.
- A downed player or a spectator can no longer buy or sell: a downed player used to buy an injector and get up alone.
- Turning restock on for a sold-out item brings it back after that time; it used to stay sold out.
- A kill pays only for an enemy with a team while a match runs, and killing the same player again pays nothing for 90 seconds. A player who leaves while downed still counts as killed by whoever downed them.
- Kill rewards, quarry drops and buyback payouts above one stack come as several stacks instead of one broken stack the client could not see.

**Airdrop, caches, quarry, modifiers**
- A cache can only be a chest, a trapped chest or a barrel, a piston cannot touch it, and a hopper minecart under it no longer drains it.
- A LOOTED cache counts as looted once three quarters of its stacks are gone; one dropped block of dirt used to stop it refilling for the whole match.
- The airdrop marks its landing spot on the map only when coordinates are announced, keeps its chunk after a restart and gets its map mark back after a match ends. Fill all fills caches in unloaded chunks once someone is near instead of loading them all at once. Removing a cache empties the container. A typo in a cache look or refill rule is refused instead of turning into the default.
- Item modifier attributes come off when the module or the modifier switch is turned off or the config changes. Effect levels from several items add up as levels, capped at X, and a value written on the item overrides the config for that item.
- Mined quarry blocks are saved every second, so a crash no longer leaves holes that never regenerate.

**Capture points and zones**
- A spectator or a dead player can no longer start a capture, and the start key is rate limited. Joining a capture removes spawn immortality.
- A capture freezes only when nobody is on the point, defenders included; before, a capturer could step out and keep the progress while defenders stood on it.
- Income and buffs run only during a match, points reset at match start before the start commands run, and a new owner no longer collects income the old one had built up.
- Point bonus holograms no longer multiply: one armour stand was added every five seconds and never removed.
- Point block protection checks the world of the point and covers explosions; an operator in creative builds freely.
- Zone rules cover pistons, item frames, paintings, armour stands and chest minecarts and boats, and PvP rules follow the owner of an arrow or a tamed wolf. A base spawn anchor keeps its height, so a base in the Nether or a bunker no longer spawns players on the roof.
- The radius, height and reset of a point reach the clients at once. Capture times and cooldowns are capped at a day instead of overflowing into negative values.

**Knockdown, combat and the match**
- A downed player whose bleed-out ran out or who gave up inside their own base now dies instead of standing up with half a heart. `/kill` works inside a base.
- Turning the knockdown module off stands every downed player up.
- Leaving the game in combat credits the kill to the last attacker; the finishing blow of a knockdown no longer restarts the attacker's combat timer.
- Team balance counts the player who switches teams, players who left before a match ended no longer keep their team into the next match, and a stream of new players can no longer hold the lobby countdown forever.
- A one-player team's surrender vote passes at once, `/bc surrender info` is for operators, and the lobby spawn is always in the Overworld.

**Network and files**
- Menu requests, the radio key and unrequested client reports are rate limited, and report text can no longer inject colours into the operators' chat.
- A broken `shop.json`, `zones.json`, `marks.json`, `points.dat`, `loot_caches.json`, loot table, quarry file, `sellmod.json` or `battlecraft.json` is set aside as `.broken-<time>` instead of being overwritten with an empty file on the next save. `battlecraft.json` and `sellmod.json` are written atomically in UTF-8, and a `battlecraft.json` saved by an older build in the system encoding is still read correctly.

Version 2026.09.26 - built and started on a dedicated server, the new commands checked over RCON; not played through, so report anything that looks wrong.

## Shelf source switch, 26 September 2026 (hotfix)

- On the add shelf of the shop, airdrop and buyback editors, All items no longer leaves both source buttons frozen: the editor rebuilds on the switch, so Inventory can be chosen again and the search field appears at once.

## Items with tags on the shelf, 26 September 2026 (v3)

- All items on the editor shelf lists what the creative inventory lists, with every variant and its tags, plus registry items that sit in no creative tab. A TACZ gun used to be a single untagged `modern_kinetic_gun`; now every gun, potion and enchanted book is its own tile, and it goes into the shop or a loot table with its tag. `shop item id` reads the item in the item argument syntax, so an id with a tag is accepted.

## Right-click menus in the editors, 26 September 2026 (v4)

- A right click on a tile, on a section in the tree or on empty space in the shop, airdrop and buyback editors selects the thing and opens a menu at the cursor. Shop items: copy, attachments, move to start or end, open to every team, delete. Sections and parts: new part, rename, add items, move up or down, delete. Loot entries: copy, attachments, move to start or end, delete. Caches: fill, empty, teleport, open the table, remove. Loot tables: test roll, add items, use for the airdrop, delete. Buyback: remove a price, change the currency.
- The menu unfolds from the click point with a slight spring, its rows slide in one after another, the highlight glides to the row under the cursor, and it shrinks and fades when it closes. Destructive entries are red and set apart by a rule; deleting a section, a part, a table or a cache asks for a second click right in the row. Esc, scrolling or a click outside closes it.

## Multi-select in the editors, 26 September 2026 (v5)

- Several tiles can be selected at once in the shop, airdrop and buyback editors: Ctrl+click adds or removes one, Shift+click takes the range from the selected tile, a frame dragged over empty space picks everything it touches, Ctrl+A takes the whole view and Esc clears it. A marked tile takes a tinted rim and a check that pops in; the frame fades in and out.
- With two or more marked, the right panel shows how many and one field for all of them - the price in the shop and the buyback, the chance in a loot table - and the same actions the right-click menu gives: copy, open to every team, delete, fill, empty or remove caches, remove prices. Dragging a marked tile carries the whole group as a stack with a count and drops it on a section or part in the tree; Delete removes the group.

## A softer visualiser, 26 September 2026 (v5)

- The island bars ease a little more: a rise now takes 48 ms instead of 40 and a fall 75 ms instead of 60, so a fade no longer drops the bars in a jerk while a hit still lands faster than the tail of a sound.

## The desktop, wallpapers and the frost motion set, 26-28 September 2026 (2026.09.28)

Built from screen recordings of macOS 27 and iOS 26, measured frame by frame rather than by eye.

- **The glass stays as it was.** A "macOS 27" glass preset with a grey film, a sharp edge and dark input fields was tried and removed together with all its knobs; saved configs that picked it fall back to the default preset. What stayed is a halo: pop-ups (hints, menus, the palette, toasts, desktop panels) barely darken the world around them on every preset. Neighbouring halos never stack and never shade another pop-up's body; the strength lives in the "Depth" group of the glass settings.
- **Frost motion set**, re-measured against a macOS 27 App Center recording at 52 fps. Enter (0.17 s) fades in linearly and settles from 1.135x zoom, with no blur. Leave (0.14 s) fades out with (1-t)^4 while a Gaussian blur grows to 2.4 % of screen width and the panel zooms to 1.056x.
- **Liquid glass eases in.** Lens effects (centre zoom, edge bend, dispersion, fresnel) ramp in over the whole enter animation of every motion set and ramp out over every leave. Before, they snapped to full strength on the first frame. First-frame skips in leave animations, the palette window and the title intro are fixed too.
- **Text moves with its glass.** During scrolling, press squash, screen entrances, value swaps with arrows and marquees, text is now placed on the pixel grid of its resting position and moves continuously instead of stepping pixel by pixel. Glyph advances and centering are measured at the resting scale, so digits no longer jump at the start and end of a press, and small dim lines no longer flicker in density.
- **Desktop main menu** (on by default; "Classic menu" in the View menu switches back, and the classic menu has a "Desktop" button to return):
  - a transparent menu bar with a sliding hover pill, and a dock that is one glass pill where only the hovered icon grows slightly;
  - a lock-screen clock: the date as plain text above digits drawn from a signed distance field (built once in the background from the bundled Inter SemiBold), so edges stay pixel-sharp at any size. The digits and the thin round colon are frosted glass modelled on the iOS 26 "Glass" lock screen: the wallpaper behind the glyph is blurred and brightened, pixels outside the glyph are left untouched. A changed digit rolls up and out while the new one rises from below;
  - a control centre laid out like macOS: Fullscreen, Dots and Discord status toggles, an Animations tile that cycles the motion set, round buttons for wallpapers, theme colour and search, and a mini player with cover art, a draggable progress bar and previous / play-pause / next. Brightness and volume stay in the game settings;
  - clicking the clock opens a calendar with month navigation and localized month and weekday names; the first day of the week follows the game language. Both popovers grow out of their menu bar item;
  - a black now-playing pill under the menu bar with cover art, a scrolling title and the visualizer. Click it to expand into a player card over the clock with the artist, a seek bar with elapsed and remaining time, and previous / play-pause / next; click outside or press Esc to collapse. It hides when nothing is playing;
  - after 2 minutes without input the desktop goes to sleep: the wallpaper blurs and dims, the dock and menu bar slide away, the clock moves to the centre and a large "Click or move the mouse to unlock" line appears. Any mouse movement, click or key brings everything back, and the waking event does not trigger anything else;
  - Spotlight search opens from any letter typed on the desktop and lights a Siri glow around the screen. It finds worlds, servers, actions, every customization tab and row, every vanilla settings page and option, and every key binding, in the current language or in English. Picking a result opens the right screen, scrolls the row into view and briefly lights it. Resource packs are left out on purpose, since the options button for them is disabled.
- **Media controls.** Play/pause, next, previous and seeking go only to the media session the island is showing, through the same Windows bridge, at most five commands a second. They are unavailable in sound-only (blind) mode.
- **Icons** are drawn in the spirit of SF Symbols by exact shapes in a shader: new play, pause, forward, backward, chevrons, calendar, chat and motion. The globe no longer has stubs above and below the circle.
- **Dotted wallpaper.** The built-in wallpaper is a lit planet, a light beam and a faint nebula, drawn as a dot matrix in black and white or in the theme colour. It assembles dot by dot once per launch; changing wallpaper shrinks the old dots while the new ones pop in, and without dots it cross-fades like macOS. When a menu opens over the desktop the wallpaper zooms, blurs and vignettes the same way the aurora background does.
- **Wallpaper window.** Wallpapers open in their own window like every other menu of the mod, with the same open and close animation, text that wraps inside the panel, and Dots and Theme colour toggles. Right-click a tile to delete it.
- **Own wallpapers.** Drop a picture, GIF or video onto the game window, or put it into `<game>/battlecraft/wallpapers/` and open the wallpaper window. Any resolution and aspect is accepted: nothing is cropped on import, the cache keeps the source aspect and is fitted to the screen when drawn, and only sources above 3840x2160 are scaled down. Animation is capped at 30 fps and 20 seconds (a longer clip is cut, not rejected). A 4K clip of 20 seconds takes about 500 MB of cache.
- PNG, JPEG and BMP are read by Java. A GIF is composited by its own disposal rules, offsets and transparency, laid over black and resampled onto a 30 fps grid; a 0 or 1 hundredth delay plays as 10, as browsers do.
- Video (mp4, mov, m4v, wmv, avi, mkv, webm) goes through Media Foundation `IMFSourceReader`, using the same bridge approach as the island: `wallpaper-import.ps1` compiles `wallpaper-native.cs` with the `csc.exe` that ships with Windows, runs PowerShell with `-MTA` and quits together with the game. A codec that Windows lacks (HEVC without HEVC Video Extensions, AV1) fails with a readable message instead of hanging.
- Playback decodes JPEG with stb_image in a small thread pool into a three-frame ring of mapped pixel buffers. The render thread only issues an asynchronous upload, so a 4K clip holds 30 fps at about 0.25 ms of render-thread time per frame. Decoding pauses when the texture has not been asked for in 2 seconds.
- **World loading screens** use the desktop wallpaper when the desktop menu is on, with the same player head animation. The settings screen no longer flickers over the desktop: the background was drawn twice per frame, and the second copy went through the settings reveal effect.
- **Smoother edges.** The minimap no longer clips its rounded corners with the depth buffer: it is drawn off screen and laid in through an exact shape mask with a one-pixel soft edge. Progress rings are drawn by exact distance too.

- **Blur in motion.** The player pill and card cross-fade into each other through a light blur (one shared morph for the HUD island and the desktop). The desktop pill sits in the menu bar row and uses the same visualizer as the HUD. Leaving menus is now as smooth as entering them, including vanilla screens.
- **Clock styles.** Right-click the desktop clock to switch liquid glass on or off, change the weight and the blur; every change animates. The digit field is more precise, so the grain is gone.
- **Menu corner shape.** Menus get their own corner shape (1-5, default 2, Apple-like continuous curvature), separate from the HUD; changes animate.
- **Marker hiding.** The points key and the player list now also fade out base, shop and map markers and quarry ore markers.
- **Wallpaper window** scrolls instead of growing past the screen; imports are capped at 2 GiB per file and 8 GiB in total; the wallpaper player frees its video memory while you are in a world.

- **Glass over glass.** Pop-ups that open over other glass (control centre, calendar, Spotlight, context menus, stacked toasts) refract and blur the glass beneath them; mod screens opened in the world refract the HUD. The backdrop is re-captured only when glass is actually under the pop-up.
- **Island.** The island never empties out: on a track change the cover, title and visualizer stay in place, and the pill and the card cross-fade into each other with a light blur only mid-way. It no longer squeezes, no longer twitches with the FPS, ping and timer digits, and closing mid-open picks up from the current shape without a jump.
- **Desktop.** The build version sits in the bottom-right corner as a quiet watermark, and the brand menu has an About BattleCraft panel. Sleep mode blurs the wallpaper more strongly, and the Dock, menu bar and unlock hint blur in and out.
- **First launch.** Greeting lines and page turns come in from a soft blur and leave into it, and letters no longer snap into place one by one.
- **Customization preview.** HUD samples follow the HUD corner shape, menu parts follow the interface corner shape.

Version 2026.09.28hotfix - built but not played through, so report anything that looks wrong.

## The island flies instead of fading, 28 September 2026 (v3)

- **Shared parts travel.** When the pill opens into the card and back, whatever both of them show is one moving piece instead of two layers fading into each other: the cover or avatar grows from the small square into the artwork, the title slides and scales from the pill line into the card heading, the elapsed time and the progress hairline move and thicken into the card bar, and the visualizer bars travel and grow into the card set. Only what exists on one side - the artist line, the card controls, the player name - fades in or out on its own. The blur still runs through the whole move and clears at the end. The HUD island and the desktop island share this.
- **Track change.** On a new track the old title and artist slide up and fade while the new ones rise into place, in the HUD as well as on the desktop, instead of swapping under the blur.

Version 2026.09.28v3 - built but not played through, so report anything that looks wrong.

## A quicker island, 28 September 2026 (v4)

- **Faster, same curves.** Opening and closing the island now takes 0.34 s instead of 0.42 s, the blur pulse on a track change 0.3 s instead of 0.38 s, and the title and artist swap 0.3 s instead of 0.36 s. The easing, the blur over the move and the flight of the shared parts are unchanged, so the motion stays smooth, only shorter. The HUD island and the desktop island share this.

Version 2026.09.28v4 - built but not played through, so report anything that looks wrong.

## The island moves like the iPhone one, 29 September 2026

The timing comes from a 60 fps screen recording of the Dynamic Island on an iPhone, measured frame by frame: the outline of the island was traced on every frame and damped springs were fitted to the curves. The HUD island and the desktop island share it.

- **Opening.** The pill first draws in to 0.815 of its width and 0.94 of its height over 0.2 s. Then it springs into the card (response 0.51 s, damping 0.815), overshooting its size by about one percent and settling back.
- **Closing.** The card springs straight back into the pill (response 0.47 s, damping 0.86), with no draw-in.
- **Each state keeps its own layout.** The pill and the card each draw their contents in their own layout; since 3 October the parts they share fly between the two again (see the hotfix below).
- **Corners.** The corner radius follows the height continuously: half the height on the pill, growing by 0.166 of every extra unit of height on the card.
- **Track change.** A new track now gives the island a short swell, peaking at about 6 % wider and 5 % taller after 0.15 s and settling with a small bounce. The contents still pass through the blur.
- **Press on the desktop.** Pressing the desktop island swells it by 9 % in width and 6 % in height. It opens or closes only when you let go, and the swell springs back with a light bounce.

Version 2026.09.29v1 - built but not played through, so report anything that looks wrong.

## The whole island blurs on the move, 29 September 2026 (v2)

- **Nothing disappears.** The contents no longer fade out ahead of the move, so the island never stands as empty glass for a moment. The pill and the card layouts cross-fade into each other under the blur: on opening between 0.12 s and 0.32 s, on closing between 0.04 s and 0.22 s, and the two always add up to one.
- **The whole window blurs.** The glass, its rim and everything on it go into one off-screen layer and blur together, and the blurred rim spreads outward by the blur radius instead of being cut at the old outline. The blur rises in 0.12 s and clears over the last 0.2 s of the move: 0.52 s when the island opens with the draw-in, 0.36 s when it closes. The FPS and ping capsule under the island stays sharp.
- **Springs unchanged.** The draw-in, the overshoot on opening, the closing spring and the swell on a track change are the same as in v1. A click in the middle of a move picks the blur up from where it is rather than dropping it to zero.

Version 2026.09.29v2 - built but not played through, so report anything that looks wrong.

## Sharp glass, flying contents, 3 October 2026 (hotfix)

The v2 blur took the whole window with it and read as the island melting rather than its contents changing, and the cross-fade still let parts vanish and reappear. This pass puts the glass back in charge of the shape and lets only what is inside move.

- **The window stays sharp.** The glass, its rim and the black capsule of the desktop island are drawn straight to the frame on every frame of a move and never leave their outline. Only the contents go into the off-screen layer, and the blurred layer is cut to the window shape, so nothing spreads past the rim and there is no glow around it.
- **Shared parts fly.** The artwork, the title, the time with its bar and the visualiser travel from their place in the pill to their place in the card and back, changing size and type size on the way. How far they have travelled is the share of the outline between the two shapes, read off the same spring that carries the outline, so they arrive together with the overshoot. During the flight they are blurred by the curve of the move.
- **Parts of one layout fade under the blur.** The artist line and the card controls, and the name on the resting pill, come and go with their own layout's share, under the same blur, so nothing pops.
- **Letters morph.** The title, the artist and the timer change letter by letter, the way numbers and labels change on iOS. The start the old and new lines share stays put, the shared tail flows to its new place, and the letters that differ change in a wave from left to right, 0.02 s apart and 0.3 s each: the old letter rises 3.5 units and fades, the new one rises in from below, and the pair always adds up to one, so the line is never empty. The timer therefore turns over a single digit each second. The pen draws whole glyphs, so a single letter fades and travels instead of blurring. The island no longer veils all of its contents on a track change, since that blur hid the wave.
- **Morph details.** Digits keep their natural widths: the cells as wide as the widest digit left uneven gaps around a narrow 1, so they are gone. The pen still advances in whole physical pixels, and when a digit of another width comes in, the rest of the line slides to its new place over the morph instead of jumping. A letter that stands in the same place in the old and the new line (a space, the slash, the colon) does not morph at all. Letters travel 2 units instead of 3.5, so they never leave their line and get cut by its edge. Extra letters of a longer old line leave together with the last new letter instead of trailing behind. The line is drawn by the same pen at rest and while it changes, so it does not twitch when a change starts or ends. On opening, the artist slides down from under the title and comes in by the square of the card share.
- **The pill bar holds still.** On the pill the progress hairline starts after the timer, and it used to start right after the current line, so every new digit of another width jerked the bar and the total time along with it. The bar now starts after the widest timer the island is already holding for its own width, and follows it with a smooth exponential catch-up (12 per second) when that width changes, while the total time slides with the letter morph.
- **The swell no longer shifts the contents.** The island's HUD box is placed by its width without the swell, and the glass swells around a fixed centre: an island pinned to a screen edge used to push its contents sideways on every new track.
- **Long titles measure where they are drawn.** The island measured its text before the scale of its HUD slot was applied and drew it inside that scale, so at any slot size other than 1.0 the pen snapped to a different size and a long title scrolled by the wrong width and pushed the other parts. The text is now measured under the same scale it is drawn in.
- **The cover turns over again.** A melt of the old cover into the new one was tried during this hotfix and dropped: the 3D turn is back in the HUD and on the desktop island. The cover turns over in 1.05 s (scaled by Cover flip speed in Customization), the back side is mashed and blurred, and the side it turns to follows the track order, so going forward and going back turn it opposite ways. The island still swells on a new track.
- **Springs unchanged.** The draw-in, the overshoot on opening, the closing spring and the swell are the same as before.

Version 2026.10.03hotfix - built but not played through, so report anything that looks wrong.

## Lyrics and fast track switches, 3 October 2026 (v3)

Skipping several tracks in a row could leave the island on a song that was not playing, or on the cover of the previous one. Both came from the media bridge, not from the island.

- **The right session.** On a fast switch the browser answers the media properties query slower than usual. The bridge waited 0.3 s, skipped the playing session and showed the next one that had a title: another tab or a paused player with a different song. The playing session now gets up to 1 s, and among playing sessions the one Windows marks as current comes first: SoundCloud does not move the session's last update time between tracks, so freshness alone picked a leftover.
- **The right cover.** Windows publishes the new title before the new cover, and Chrome can deliver the previous track's picture after the new title. The bridge took the first picture after a title change and stopped looking. Covers are now compared by content (FNV-1a) on every poll: the previous track's picture is held off for six polls, and a picture that arrives late replaces a wrong one mid-track. A track whose cover matches the previous one (same album) still turns the cover after the wait.
- **Faster settling.** After a track change the bridge polls about every 0.1 s instead of every 0.5 s until the title and the cover settle.

### Synced lyrics

The line being sung takes the place of the title in the HUD island and in the desktop island of the main menu, and the title moves next to the artist in the card. During the intro, a break longer than 4 s and after the last line the title comes back. Lyrics are on by default: **Customization > Island > Lyrics**, with **Lyrics offset** from -3 to +3 s for lyrics that run ahead of or behind the singing.

- **Lit with the voice.** Every letter of the line gets its own time window: from the word timings when the lyrics have them, otherwise the line is split evenly. Sung letters are at full ink with the glow, the coming ones at 42 %, and the letter being sung lifts 0.55 units and settles. The soft edge of the sweep spans one and a half letters, so it follows the tempo.
- **Paced by the song.** Lines change with the same letter morph as the title (`UiMorphText`), but the change takes at most 30 % of the line: from 0.14 s in fast verses to 0.6 s in slow songs.
- **One width per song.** The island keeps the width of the longest line (within the usual title limit); a longer line scrolls after the sweep instead of on its own clock. A long line that was scrolled leaves from where it stood when the next one comes in.
- **Where the text comes from.** [lrclib.net](https://lrclib.net), a free public database of synced lyrics, over HTTPS; the title and the artist are sent there. Titles are cleaned of platform noise (`(Official Video)`, `[Lyrics]`, `feat.`, `- Topic` and `VEVO` channels, the artist written into the title). The lookup tries the full artist, then the first of the co-artists, then a free query, half a second apart. A candidate must match the title, the artist and the length within 3 s, and the text must have at least 4 lines with growing timestamps that end by the end of the track; junk entries like `[00:00.00]probe` are dropped.
- **The updater.** One request at a time, only for a track that has played for 1.2 s, no more than once every 3 s and 10 times a minute, on a monotonic clock. Server failures double the pause from 15 s up to 2 minutes; a 503 or a broken connection never records the song as missing. The response is parsed as a stream that skips the plain-text copies (a rap search reply is over 800 KB), capped at 4 MB, and the body read is closed by a 10 s deadline. A reply is stored under its own track key, so a late reply for the previous song never lands on the current one. Found and missing lyrics are cached in `.minecraft/battlecraft/lyrics` (up to 300 files, misses rechecked after a day), outside the config folder that the server compares.
- **Hostile text.** Track titles, artists and lyric lines are cleaned of control and format characters (zero width, direction overrides), the section sign and stacked combining marks, and capped at 200 characters, so a crafted title cannot cost thousands of glyphs a frame.

### Audit fixes

- **Bridge.** A write error is retried instead of leaving the track without a cover; a late picture of the previous track can no longer replace the right one; a session closed right after a track change no longer keeps the bridge polling five times faster. Paths are passed literally, so game folders with square brackets start the bridge. Covers are checked by their header before decoding, metafiles are refused and pictures are shrunk to 512 px. The library is named by the hash of its source and built through a staging file, so a stale or planted library is never loaded.
- **Game side.** Bridge lines are published under the monitor that retires the bridge, the restart count resets on the first good line, NaN bands are dropped, the cover file is read whole and capped at 8 MB, and the bar colors land together with their own cover. The pill row of an untimed track no longer widens the pill past the title limit.

Version 2026.10.03v3 - built but not played through, so report anything that looks wrong.

## Lyrics in step with the voice, 3 October 2026 (v4)

- **Pace from the gap.** An LRC line only has a start, so how long it is sung has to be estimated. The sweep now takes 92 % of the gap to the next line, within 6 to 25 letters a second, instead of a fixed 110 ms per letter, and its time is split by letter weight (letter 1, space 0.3, punctuation 0.25), so it no longer runs ahead in slow songs or lags in fast verses. The track clock itself was measured: Spotify's position plus the snapshot age stays within 50 +- 1 ms of real time over 30 s.
- **Line lead.** A new line is picked 200 ms before it starts, so its letter morph is done by the first word.
- **Smooth scrolling.** A long line follows a continuous position inside the line (a fractional letter index between window starts) and catches up with it exponentially; before, it jumped to the next letter each time one finished lighting.
- **Cover color.** The letter being sung takes on the cover color (the visualizer tone, or the accent when cover colors are off) on top of the lift.
- **Width.** The island stays at the title width on a track change, grows to the longest line smoothly (about 0.5 s) when the first line starts, keeps it through breaks and shrinks after the last line. The desktop island keeps both widths and blends them each frame.

Version 2026.10.03v4 - built but not played through, so report anything that looks wrong.

## Silk typeface, 3 October 2026 (v5)

The type of the Glass MediaPlayer Island is now a typeface of its own here, **Silk**, and the default for new players.

- **Why it looks different.** The other raster faces bake the glyph six times over and squeeze it in the shader through nine taps with gain and `smoothstep` thresholds: a crisp edge, but the soft rim turns dark and thin strokes break. Silk keeps the glyph colour constant and sends coverage only to opacity, with no thresholds, so the anti-aliased edge never darkens into a rim.
- **Same density as the island.** The island keeps a copy of the font for every pixel density (1 to 6 in steps of 0.25) so that a texel lands on a screen pixel. Here the atlas is baked with headroom instead, and each screen pixel gets the true average coverage over its area (a 4 x 4 grid inside the pixel footprint): the same share a one-to-one raster gives. Coverage goes through a power of 0.85, as on the island, to give thin strokes back the density that anti-aliasing takes from them at small sizes.
- **Glow.** Picking Silk on the setup screen or in Customization sets the glyph glow to the island's soft halo (3 % per copy at 0.7 units, no colour lift); the sliders can bring your own back. Sharp still turns the glow off.
- **Lyrics glow.** The letter being sung now glows with the cover colour here too: the pen draws glyph by glyph, so the halo of one glyph is raised while it is drawn (`GlyphTone.glow`, `GlowGlyph.boost`) without touching the halo of other text.

Version 2026.10.03v5 - built but not played through, so report anything that looks wrong.

## Held words and the line change, 3 October 2026 (v6)

- **Held words.** An LRC line only has a start, so a held word sent the sweep ahead of the voice. A second source now gives word timings: NetEase Cloud Music (music.163.com, yrc), where every word has its own start and length (in Never Gonna Give You Up the word "love" is held for 2.34 s). The sweep crosses each word in exactly its length and waits on a held one. Sources in order: LRCLIB with word timings, NetEase yrc, LRCLIB line timings, NetEase line timings; a song must match the title, the artist and the length within 3 s. Word timings exist mostly for popular western songs; Russian and niche songs keep the line timing with the estimated pace. Spicetify sources that need a Musixmatch or Spotify token are not used: such a token is obtained around their terms. (Since 5 October the Spotify and Spicy Lyrics texts come through the Spotify bridge, under the Spotify app's own session.) The core is shared with the Glass MediaPlayer Island.
- **Leaving line.** The leaving line keeps the look it had in its last frame (dimmed letters, cover color, glow) instead of snapping to plain ink.
- **Hidden letters.** A scrolled line fades at the slot edges during the change too (`UiRender.marqueeFrom` around the morph), so letters already past the edge stay hidden.
- **Whole-line change.** A lyric line changes as one wave: a shared ending of two different lines (a period, one letter) no longer slides to its new place.

Version 2026.10.03v6 - built but not played through, so report anything that looks wrong.

## The last letters finish lighting, 3 October 2026 (v7)

- **A line finishes before it leaves.** The next line is picked 300 ms before it starts, and word-timed (yrc) lines follow each other with 30-60 ms gaps, so the last 1-3 letters left half lit, blue and stuck mid-lift: a frame-by-frame check of a word-timed song found it on 56 of 59 line changes. The line schedule is now compressed as a whole so the last letter is lit 40 ms before the change; word proportions and held words keep their shape. The check now finds none.
- **First letter in place.** The 300 ms lead covers the letter morph, so the first letter has arrived before it lights.
- **Short fast lines.** Every letter takes at least 110 ms to light, so the lift and glow show on fast lines too.

Version 2026.10.03v7 - built but not played through, so report anything that looks wrong.

## Lyric line changes and held words, 3 October 2026 (v8)

- **Edges on a line change.** During the letter morph both lyric lines faded at the slot edges under one mask built from the new line. When the new line was longer than the slot, the last letters of the finished line dropped into shadow (white, then back to blue). When the old line had been scrolled, the first letter of the new line went through its lift in shadow and then popped to white. Each line now fades by its own scroll, the same way it does at rest (`UiMorphText.drawLeaving` / `drawArriving`, `UiRender.marquee`), in the HUD island and the desktop island.
- **Hand-off.** The leaving lyric line rises and fades as a whole during the first 45% of the change, and the arriving wave starts at 20% and ends on time, so two different lines no longer sit on top of each other.
- **Held words.** A word at least 1 s long and at most 12 letters (the Beautiful Lyrics rule) gets an accent: each letter grows by 10% around its centre, stands higher, glows in the cover colour and thickens with a second copy offset by a fraction of a font unit (`GlowGlyph.weigh`). The accent follows the Beautiful Lyrics glow curve (up in the first 15% of the letter window, held to 60%, gone by the end of the word), so it is off by the line change. Needs word timing.
- **Lift direction.** The letter being sung now rises, as intended; it used to dip.

Version 2026.10.03v8 - built but not played through, so report anything that looks wrong.

## Lyrics from the Spotify app, 5 October 2026

- **Spotify bridge.** When music plays in the Spotify desktop app with [Spicetify](https://spicetify.app), the extension [`glass-lyrics-bridge.js`](https://github.com/pers1k1/Mediaplayer/tree/main/spicetify) hands the island the lyrics Spotify itself shows: first the line-synced Spotify lyrics (Musixmatch), then, if Spicy Lyrics is installed, its word-timed lyrics. The bridge reads the cache Spicy Lyrics fills on every track change and sends no requests to the Spicy Lyrics server. No token or cookie reaches the mod: the extension posts a parcel to `http://127.0.0.1:47823/lyrics`.
- **What the game accepts.** It listens on 127.0.0.1 only and takes a parcel only from origin `https://*.spotify.com`, which a browser page cannot fake. The body is capped at 600 KB, the text goes through the same parsers and checks as the server replies, and the track must match the title, the artist and the length within 3 s (`SpotifyBridge`, `BridgeExchange`, `BridgeParcel`).
- **Source order.** Word-timed lyrics from the bridge, word-timed LRCLIB, NetEase yrc, line-synced lyrics from the bridge, line-synced LRCLIB, line-synced NetEase. Word-timed lyrics that arrive after line-synced ones replace them on the fly. If the game starts mid-song, the extension repeats the parcel every 10 s until the port answers. A busy port or a Java build without `jdk.httpserver` only turns the bridge off, with a line in the log.
- **Setting.** **Spotify bridge** in the island group of the customisation screen, on by default (`islandLyricsBridge` in `battlecraft-hud.toml`). The core is shared with the Glass MediaPlayer Island.
- **Install.** Put `glass-lyrics-bridge.js` into `%APPDATA%\spicetify\Extensions`, then run `spicetify config extensions glass-lyrics-bridge.js` and `spicetify apply`.

## Every /bc screen is an editor, 5 October 2026

The capture points, zones, marks, kill reward, teams, immortality and the `/bc` hub itself now open as the same editor the shop, the airdrop and the buyback use: what you edit on the left, what it looks like in the middle, every property of the chosen thing on the right, a right-click menu on anything, numbers typed or stepped and sent after a short pause, Delete twice to remove.

- **A map in the middle.** Points, zones and marks sit on a map of the terrain you have explored, with the grid, your own arrow and each area drawn in its shape and colour. Wheel zooms around the cursor, dragging empty ground pans, picking a thing in the list on the left glides the map to it. **Drag a point, a zone or a mark to move it**; it stays where you dropped it until the server answers. Right-click a thing for teleport, move to me, colour, owner, reward and delete; right-click empty ground for "New ... here". **To Me** brings the map back to you.
- **Creating on the map.** New point, New zone and New mark open a form on the right with the name field already focused and a pulsing outline on the map at your position; click or drag on the map to place it, the height is taken from the ground there when the chunk is loaded. Zones and marks get a free `zone_N` / `mark_N` id you can overwrite.
- **Capture points.** Area, capture, owner and display, reward, income, owner effect, commands and actions sit in one column instead of four tabs; the common protection and marker rules have their own node. **Reward and income are shown as the item itself**: click it to open the shelf (inventory and every item with search) and double-click to assign. An item from the inventory keeps its tags, so a TACZ gun keeps its gun. The effect is sent as soon as the typed id is an existing effect.
- **Zones.** Kind, owner, colour, area, marker, spawn and all eleven rules in one column. Moving a zone carries its spawn anchor with it.
- **Marks.** Label and extra lines, kind, colour, size, range, who sees it and the hide zone in one column; a hide zone is drawn on the map around the mark.
- **Kill reward.** The reward is a tile of the item with its count, a turntable preview and a shelf to change it. The item id is now quoted in the command, so ids with a namespace are accepted.
- **Teams.** Teams are banners in their colour with the player count; the colour is picked on the right (vanilla `team modify ... color`), the members are listed, New team keeps the quick red, blue, green and yellow.
- **Immortality.** Online players are heads: an immortal one is lit and shows the seconds left. Double-click grants or removes, Ctrl and a drag box select several for a group grant.
- **The `/bc` hub.** Match shows your actions and the operator levers, and in the lobby the start checklist as tiles: a met condition fades, double-click fixes what can be fixed. Sections are tiles with item icons, double-click opens one. Modules are tiles that fade when off; double-click toggles, a group can be switched at once. The match numbers stay rows, one group per node (lobby, teams, surrender, stamina, place), and so do the start, stop and surrender command lists. Start match / Stop match sits in the header; stop asks for a second press.
- **New commands.** `capturepoint|finalpoint setposition <name> <pos>`, `battlecraft zone edit <id> at <pos>` and `battlecraft mark edit <id> at <pos>`. The position must be inside the world; no chunk is loaded for it. The capture point menu snapshot now carries the position, the world and the reward and income items with their tags.
- **Not changed.** Customisation already edits with a live preview and keeps its own layout. Game rules, knockdown, combat timer, map sharing, announcements and the config guard have no visible thing to put in the middle and stay panels of rows. The quarry and item modifiers do have one (blocks and items) and move to the editor in a later pass.

Version 2026.10.05 - built and started on a dedicated server; not played through, so report anything that looks wrong.

## The rest of /bc in the same editor, 5 October 2026 (hotfix)

- **Quarry.** Every quarry block is a dot on the map: green when ready, grey while it grows back, the name shows on the chosen and the hovered one. Pick a block to set its own regrowth, return it to the default, teleport or take it out of the quarry, with no need to look at it. Block kinds are tiles of the block with their regrowth and yield multiplier. Common holds the common regrowth, the module switch and the old at-cursor actions. New command `quarry at <pos> remove|cooldown set <seconds>|cooldown reset`.
- **Item modifiers.** Items are tiles, the first is whatever you hold. The right column lists what is already on the chosen item, a click on a line removes it, and below are the new effect and new attribute forms with the result spelled out; the held item also gets its lore. Add item opens the shelf: double-click a kind to start giving it modifiers.
- **Panels.** Game rules, knockdown, combat timer, map sharing, announcements and the config guard use the same editor frame: pages on the left, rows in the middle, and on the right what the page does. Knockdown, combat timer, map and quarry have the module switch on the right, the same one as the module tile in the hub.
- **Motion on the map.** A new point, zone, mark or quarry block grows in, a removed one fades and shrinks, one moved by Move to me or by another operator glides to its new place, and the map eases in to its zoom when it is shown again.
- **Gone.** The item picker window: every place that assigns an item now uses the shelf of its editor.

Version 2026.10.05hotfix - built and started on a dedicated server; not played through, so report anything that looks wrong.

## The Spotify bridge reaches the game, 5 October 2026 (v3)

- **The bridge listened on IPv6 only.** Under Forge the Java loopback address resolves to `::1`, while the Spicetify extension posts to `127.0.0.1:47823`, so its connections hung and no Spotify or Spicy Lyrics text ever reached the island; it fell back to LRCLIB and NetEase. The bridge now binds `127.0.0.1` explicitly (shared lyrics core, synced from Glass MediaPlayer Island 1.0.6).
- **Syllables.** Spicy Lyrics marks some songs up by syllables: each syllable keeps its own time window and the letters inside it light one by one, so such songs follow the voice more closely than word timing. Songs Spotify itself marks up by syllables (`SYLLABLE_SYNCED`) were dropped by the extension; their line timings are now sent as line-synced lyrics.
- **Update the extension.** Take `glass-lyrics-bridge.js` from this release, replace it in `%APPDATA%\spicetify\Extensions` and run `spicetify apply`.

Version 2026.10.05v3 - built; the bridge fix is not yet checked in game.

## Lyrics by syllables, 5 October 2026 (v4)

- **Syllables like Spicy Lyrics.** Lyrics light and lift by syllables. Spicy Lyrics syllables are used as they come; words from yrc, LRCLIB and line-synced lyrics are split by vowels (Russian and English: one consonant between vowels goes to the next syllable, two or more split after the first, ь, ъ and й stay with the previous one).
- **Several letters at once.** The soft edge of the highlight spans half a syllable, so a few letters glow together like a gradient instead of one letter at a time.
- **Calmer lift.** A syllable rises as a whole in 170 ms with a light wave across its letters (up to 70 ms), grows by 3.5%, stays raised while it is sung and settles in 0.42 s, so neighbouring syllables flow into each other. Each letter used to hop separately in its own short window. Held words lift a little less on top of this.
- The same change is in Glass MediaPlayer Island 1.0.7.

Version 2026.10.05v4 - built; not yet checked in game.

## Kugou lyrics and a brighter sung syllable, 5 October 2026 (v5)

- **Kugou without Spicetify.** A third source of word-timed lyrics: Kugou (`lyrics.kugou.com`, KRC format, no token). It covers Western songs missing from NetEase yrc. The text comes compressed and XOR-ed with a fixed key; it is inflated with a 1 MB cap and goes through the same yrc parsing and checks. Kugou search does not understand Cyrillic, so no request goes there for Cyrillic titles; Russian songs stay with LRCLIB, NetEase and the Spotify bridge. QQ Music is not used: its QRC is encrypted with a non-standard DES and the catalogue is the same.
- **Source order.** Word-timed lyrics from the bridge, word-timed LRCLIB, NetEase yrc, Kugou KRC, line-synced lyrics from the bridge, line-synced LRCLIB, line-synced NetEase. The lyrics setting hint now names Kugou among the services that receive the title and artist.
- **Brighter sung syllable.** On a dark cover the sung letters used to be dimmer than the sung ones: the cover colour mixed into them was darker than white. It is now lightened towards white first, and the glow of the sung syllable is a little stronger, as in Spicy Lyrics.
- Credit lines like "Lyrics by:" and "Composed by:" are dropped from word-timed lyrics.
- The same changes are in Glass MediaPlayer Island 1.0.8.

Version 2026.10.05v5 - built; not yet checked in game.

## Shop sale windows, team treasury, own avatar and a HUD that follows the screen, 5 October 2026 (v6)

- **Silk by default for everyone.** Silk was already the default for new players, but with the generic text glow (0.26) instead of its own soft halo, and players with an older config kept their old typeface. The config moves to version 4: every existing config switches once to Silk with its halo (alpha 0.03, spread 0.7, no lift), a first start gets the same, and "Reset interface" returns to it. The typeface can still be changed afterwards. The Silk card in the first-start wizard carries a "Recommended" mark.
- **Sale window for shop items.** Each item can open N minutes after the match start and, optionally, close M minutes after it (studio: Sale window in the item inspector; command `shop item opens|closes <section> <id> <seconds>`, 0 removes the bound). Closing must come after opening; moving the whole window later (0-5 min to 10-20 min) works, because an opening past the old closing removes it until the new closing arrives. The server checks the window on every purchase by the match clock; outside a match a timed item is locked, so it cannot be bought in the lobby before the start; with the match core switched off the windows do not apply. The match clock is now saved every minute, so a server crash mid-match no longer restarts the windows from zero. In the shop a locked item sits under a shade with a padlock and a countdown ("in 4:30", "5:00 into match"), a closed one says "Closed"; when the window opens, the shackle flips open and the shade melts away. Prices, countdowns and restock timers on tiles roll digit by digit like the island timer. Timed items carry a "timed" mark in the studio.
- **Team treasury.** Point income can now go into a server-side treasury of the owning team (Points, Common: "Point income": to the treasury - default, split evenly, full amount each; command `capturepoint incomepayout treasury|share|each`). This closes a hole: income used to be paid in full to every online team member, so a team of five earned five times more and offline players got nothing. The treasury opens from the shop ("Treasury N" at the bottom of the section list) in the team's own or a neutral shop, never in another base's shop. Nothing can be put in: there is no way in except point income; it is not a block, so hoppers, hopper minecarts, pistons and explosions cannot reach it. Only the owning team sees and takes it, the server checks team, shop zone, being alive and standing, and the request rate on every take, and checks that the slot still holds the same item (two players pressing at once cannot take the neighbouring stack). Only what fits into the inventory is handed out, the rest stays in the treasury: items are never dropped where an enemy could pick them up. Every take is announced to the team in chat. The treasury has 54 stacks, overflow beyond that is lost and announced; it is cleared at match start and end and survives a server restart. "Split evenly" divides the sum between online members and rotates the remainder. In every mode income that does not fit into a player's inventory goes to the team treasury instead of being dropped at the point. The treasury cannot be used in creative mode (a creative inventory swallows items it has no room for). Leaving a world and opening another no longer carries the treasury over.
- **Choose the avatar.** Customisation, Island: "Avatar source" - Discord, skin head or own picture. "Own picture" opens the Windows file dialog (png, jpg, bmp, gif up to 16 MB and 16384 px per side); the picture is centre-cropped to a square, scaled down to 256 px and copied to `battlecraft/avatar.png`, so the original can be moved or deleted. It is shown only to the player and is never sent to the server. Until the chosen picture is ready the skin head stands in.
- **HUD follows the screen.** The HUD used to grow with Minecraft's integer GUI scale and jumped in steps (1080p: 4, 1440p: 6). Now it keeps the same share of the window at any resolution and any GUI scale: 4 pixels per HUD unit at 1920x1080, proportional to the smaller side relative to 1920x1080 (so a narrow window does not push it off screen), never below 1.5 pixels per unit. The HUD scale slider still applies on top. Customisation, Interface: "HUD follows resolution" switches back to the old behaviour.
- **Lyric glow does not cut off.** The sung syllable now holds the cover colour and glow while it is sung and fades out over 0.38 s after it ends, as in Spicy Lyrics. Before, the colour lasted only while each letter lit up, so the highlight dropped when the next word started, and the halo of a held word vanished in a single frame. Lyrics search folds "ё" into "е" (Yandex Music writes "ё", lyrics databases often do not) and strips "(prod. X)" from SoundCloud titles. The same changes are in Glass MediaPlayer Island 1.0.9.
- **Dragging in the editors.** A carried tile, a section row and an item from the shelf are drawn above every window and outside their clipping, so they can be carried past the window edge without disappearing. Before drawing them the interface is re-captured, so their liquid glass refracts the tiles and rows underneath instead of only the world. Grabbing lifts the tile with a growing shadow; releasing lands it into its slot while the lift settles; a tile dropped onto a section flies into that row and fades, and the old slot empties at once. Section rows lift and settle the same way. Map pins in the map editors rise above their shadow while held; in the HUD editor the held element gets a halo that settles on release.
- **Section counts.** A shop section counts only its own items (a subsection counts its own), so moving an item into a subsection changes both numbers. The numbers change on drop, without waiting for the server, and roll digit by digit.

Version 2026.10.05v6 - built; not yet checked in game.

## Tiles that pick up and land smoothly, a lyric word that settles, 9 October 2026

- **Picking up.** A tile in the editors no longer jumps its centre under the cursor when it is grabbed: it glides from its slot to the cursor in about a tenth of a second while it already follows the hand. A section row in the list on the left does the same.
- **Letting go.** A tile released without a move (on its own place or outside the grid) used to snap back into its slot: the editor reset the smoothing at once. It now glides back. A tile moved to a new place glides there, and when the server answers, the smoothing follows the tiles into their new order, so neither the tile nor its neighbours click into place at that moment. A section row dropped on a new place waits there for the server answer and the list then moves under it; rows that change place glide instead of jumping.
- **Lyric word settles.** The sung word rises a little, as before; when the line changed, the lift of the word just sung dropped to zero in a single frame. The leaving line now carries the lift, growth and held accent it had in its last frame and fades out with them. The same change is in Glass MediaPlayer Island 1.0.10.

Version 2026.10.09 - built; not yet checked in game.

## Map labels and the colour window lift when carried, 9 October 2026 (hotfix)

- **Map labels.** A label on the big map is held by the point it was grabbed at instead of jumping its centre under the cursor on the first move. While carried it rises 2.5 pixels over a shadow of its own text left on the map and stops pulsing; on release it settles back onto its new place while the shadow fades.
- **Colour window.** The colour window, dragged by an empty spot, rises 2 pixels, its rim brightens and a shadow grows under it; on release it settles back smoothly.

Version 2026.10.09hotfix - built; not yet checked in game.

## White lyric highlight, 10 October 2026

- **White highlight.** The syllable being sung now lights up and glows in white on any cover instead of taking the cover colour; the visualiser keeps the cover colours. The same change is in Glass MediaPlayer Island 1.0.11.

Version 2026.10.10 - built; not yet checked in game.

## A new airdrop on GeckoLib, 13 October 2026

The airdrop is drawn by GeckoLib 4.8.4 now, so the model and its animations come straight out of Blockbench: the source is `art/airdrop/airdrop.bbmodel`, and the GeckoLib plugin exports `geo/entity/airdrop.geo.json` and `animations/entity/airdrop.animation.json` into the mod without any code to convert. GeckoLib is not packed into the jar; the airdrop module requires it, and the pack already carries it for SuperbWarfare, on the client and on the server.

- **Model.** A domed canopy of eight two-tier gores in alternating khaki and olive with a hem, eight lines to a ring and four straps from the ring to the corners of the crate. The crate stands on a pallet, has corner guards, bands and two clasps, and it is hollow: once the lid is open the cargo inside can be seen. A red strobe sits on one end and a signal flare on the other. No two faces of the model lie in the same plane facing the same way, which is what made parts of the old model flicker; the build script checks that before it writes the model.
- **Animations.** The canopy opens with an overshoot when the drop appears, then swings as a pendulum with the canopy breathing and lagging behind the crate; the swing speeds up with the fall. Ten blocks above the ground the swing settles. On landing the crate squats from the impact, the lines go, and the canopy deflates and slumps to one side. The clasps flip open and the lid swings back with a bounce. Anyone who comes up to a drop that has already landed or opened sees it lying as it is, not the landing or the opening played again.
- **Light.** The strobe flashes twice a second in red, glows at night through a glow mask, and carries a halo that faces the camera and grows with distance so it can be picked out from afar. It goes dark once the drop has been emptied. The world around it is not lit: that needs a dynamic light mod.
- **Smoke.** The flare burns with a flame and sparks and leaves a trail of red signal smoke in flight; after landing it sends up a red column until the drop is emptied. The smoke is visible beyond 32 blocks and turns grey as it thins out.
- **Dust.** Landing throws a ring of particles of the block under the crate and puffs of dust that run out along the ground. A drop that arrives already lying on the ground raises nothing.
- **Sounds.** The canopy opening flaps when the drop appears, and landing is a heavy wooden thud with the canopy collapsing. The lid still opens silently.

## Two kinds of money and transfers between players

The server picks one currency mode for everything that pays or charges: shop purchases, the sell-all
button, kill rewards, capture rewards, point income and the team treasury.

- **Item** (default, as before): money is the currency item from `sellmod.json`, and a balance is the
  number of those items in the inventory.
- **Account**: money is a number on the player's account, kept in `<world>/battlecraft/wallets.json`.
  A reward or income paid in the currency item goes onto the account; any other item stays an item.
  Taking the currency item out of the team treasury credits the account, and the sell-all button takes
  loose currency items at face value.

Switching modes converts nothing: accounts wait in the world file, items stay items. Account mode has
its own settings: the currency name (empty means the translated "coins"), an icon (any item; none means
the built-in coin), "reset accounts at match start" (on by default, sets every account to the starting
balance), the starting balance and the share of the account lost on death (goes to the killer if a
player killed you, burns otherwise; only during a match).

Any player can send money to anyone online with `/battlecraft pay <player> <amount>` or from the shop
window. The server checks the amount, the sender's balance, that the recipient is online and not the
sender, and the rate; a knocked-down player cannot pay. In item mode the items move from one inventory
to the other, and a recipient without room for the whole sum gets nothing - the transfer is refused
rather than dropped at their feet. Every account keeps its last 16 operations.

Operators: `/battlecraft money` (permission 2) - `info`, `get|history <account>`,
`set|add|take <account> <amount>`, `reset`, `mode item|account`, `name [text]`,
`icon hand|slot <n>|item <id{nbt}>|clear`, `startbalance <n>`, `deathloss <0..100>`,
`resetonstart <true|false>`. The shop editor reads the same data from the `money` menu snapshot.

Fixed along the way: a shop price is never negative (a hand-edited `shop.json` could make a purchase
pay the buyer), the purchase total is counted in 64 bits, money is taken before the stock, and an
oversized bundle that does not fit is dropped in proper stacks.

### Where money shows up

- **HUD** (bottom right): the balance with the currency icon. In account mode that is the operator's icon
  or, without one, a drawn coin; in item mode the currency item, as before. Incoming money still flashes
  `+N` above the card.
- **Shop**: the balance plate, tile prices, the price line and the buy button speak the chosen currency
  (icon and name). The **Transfer** button next to the balance opens a transfer window: faces of players
  online as tiles (teammates first, search by nick), the amount typed on the keyboard with `+10`,
  `+100` and `All`, a "you will keep N" line, a second press to confirm, and the server's answer
  (sent, or why it was refused) right in the window.
- **Team treasury**: in account mode taking the currency item says "to account" and explains that it is
  credited, not put into the inventory.
- **Shop editor**: a **Currency** node under the sections. Accounts are tiles (head, nick, balance; online
  first, offline dimmed), with multi-select and a right-click menu (credit, debit, zero). The right
  column edits the selected account (balance typed in, quick credit or debit, its last 16 operations),
  a group (one amount for everyone selected) or, with nothing selected, the currency itself: mode
  (switching asks for a confirmation and says what happens to the money already held), the currency
  item and the account icon from the item shelf, the name, the starting balance, the death loss and the
  match-start reset. Every number is typed, not dragged.

## Crafting bans

An operator can close the recipes of any item. Each ban has a phase: **always**, **only in a match** or
**only in the lobby** (with the match core switched off a match always counts as running). The ban sits in the recipe lookup itself, so it covers the crafting table and the
inventory grid, furnaces, smokers, blast furnaces, the campfire, the stonecutter, the smithing table,
the recipe book (it still fills the grid, but no result appears) and modded machines that take their
recipes from the recipe manager, including the TACZ gun smith table. If the same ingredients also make
an allowed item, that recipe is used instead. A furnace already smelting a banned item stops on the
next tick, and a phase change takes effect within a second.

- **Matching.** A ban without a tag closes the item entirely. A ban added from a stack keeps only the
  tags that define the variant (potion, stored enchantments, TACZ `GunId`, `AmmoId`, `AttachmentId`,
  `BlockId`), so one potion or one gun can be banned while the rest stay open; wear, names and loaded
  ammo are ignored.
- **Client.** The ban list is sent to every player, so the stonecutter and the smithing table do not
  show a result the server will not hand out. An item tooltip says "Banned on the server", or "Banned
  in a match" / "Banned in the lobby" while its phase is not on.
- **Commands** (permission 2): `/battlecraft craft` opens the editor, `ban <item> [always|match|lobby]`,
  `unban <item>`, `phase <item> <always|match|lobby>`, `list`, `clear [always|match|lobby]`. `unban`
  and `phase` complete over the current bans.
- **Editor** (`/bc` -> Crafting bans): phases on the left with counts, banned items as tiles, dimmed
  while their phase is not on. Drag an item from the shelf onto the grid or straight onto a phase,
  or double-click it; drag a tile onto another phase to move it; Delete or the right-click menu lifts
  a ban; multi-select moves or lifts a group. The right column shows the item on a turntable, its
  phase, whether it holds right now and how many recipes it closes.
- **Storage.** `<world>/battlecraft/craft_bans.json`, written atomically. A file that cannot be read is
  set aside as `.broken-<time>`; an entry naming an item that is not in the pack is kept in the file
  untouched.

## Numbers that change digit by digit

Every number the HUD and the world tags show changes the way the island timer does: digits that
stay put do not move, a changed digit slides out and the new one slides in from below (from above
when the value goes down). Numbers that change many times a second (range to a tag while running,
capture percent, air, stamina, coordinates) take a shortened stroke and settle at most ten times a
second, so they never smear.

- **Covered:** money and pending money, the lobby countdown, its waiting list and the auto-pick
  timer, the surrender vote,
  boss bars (the combat timer), countdown toasts and the kill streak, the scan progress, goggles
  charge, ammo, spare ammo and fire mode, health, food, armour, air, stamina and mount health, item
  counts in the hotbar and offhand, effect durations, FPS and ping on the island, the radio talk
  timer, titles and the action bar, capture progress and its state tag, the scoreboard and match
  clock, the return-to-point card, ranges on point, base, shop, cache and quarry tags, cache refill
  and quarry return timers, knockdown bleed-out and revive progress, stacked damage numbers and the
  minimap coordinates.
- Text with several colours or legacy `§` codes is drawn as before, without the digit motion.
- A card whose width depends on its number holds its recent widest size, so 9 -> 10 -> 9 does not
  shake its neighbours.
- **In menus too:** counts in the editor navigators, plates and badges on editor tiles, the stats
  plate, read-only rows, number rows stepped with the arrows, shop prices, stock and restock timers,
  the balance, the treasury, the lobby, the desktop mini player, the server list and the gun bench
  stats. A number being typed or dragged with a slider is shown as is, without the motion.

## Editor tiles fill the row

Editor tiles in `/bc` (shop, airdrop, hub, modifiers, quarry, points, teams and the rest), the item
shelf and the attachment bench are sized from the width of their window: four tiles across the editor
canvas from edge to edge (about 72 units each instead of 58 with a strip of empty space on the right),
and everything inside a tile grows with it. Hovering a tile no longer pops up a second name over it:
the name on the tile is the only one, and a long name scrolls inside its box. Glass that lies over
item icons (a tile being dragged, the right-click menu, hints, the loot trial window) now bends the
icons beneath it instead of letting them show through.

## Letters come to rest without a jump

At the end of an animation text used to step to a neighbouring pixel, and some value switches (the
window motion row, for example) trembled for a moment once they settled. Every animated pose around
text now goes through the rest frame, the resting place is rounded once and kept, and a line whose
place moved glides onto the pixel grid in a third of a second. This covers menus, editors, the HUD,
the desktop and vanilla screens drawn with the mod's pen.

## Customization is an editor like the others

The customization screen uses the same layout as the `/bc` editors: tabs and their groups on the
left, a live sample of what is being changed in the middle (the glass panel, the palette, the HUD
element drawn by its own code), the controls of the group on the right, search in the header and a
right-click menu. Presets, built-in and your own, are tiles in one gallery with apply, rename,
duplicate and delete. The desktop search still jumps to a group and highlights the row.

## Team select

The lobby screen shows teams as glass columns in their colour with the players' heads. Click a
column (or press 1-9) to join; your own head shows where it will go and then flies there. Columns
that cannot be joined (full, switch on cooldown, match running, mode off) are dimmed with the reason.
The title plate is now measured by the title typeface itself, so "TEAM SELECT" no longer sticks out
of its glass.

## A frost exit without a frame drop

Leaving a screen with the frost motion set blurred the whole screen with a 41-sample disc every frame,
which cost 2-21 ms per frame at 1440p and more at 4K. The same blur is now built from downscaled
separable passes: 0.4-0.7 ms at 1440p, with the look matched against the old pass.

## Holes closed in this pass

- Taking a craft result computed before a ban could duplicate the ingredients; the leftover is
  always counted from the real recipe now.
- The recipe book, recipe rewards and knowledge books are not affected by bans, so a ban never wipes
  recipes from a player's book.
- A transfer to a dead player in item mode is refused instead of burning the money.
- Turning the sell module off also stops transfers, death loss and the match-start reset.
- Selling everything in item mode is capped by the room for the currency items, so it cannot drop
  millions of item entities.
- The starting balance can be spent but not sent, so fresh nicknames on an offline-mode server cannot
  feed one main account.
- An unknown phase in `craft_bans.json` is kept as written instead of quietly becoming "always".
- Team select and ready requests are rate limited on the server.

## Airdrop smoke

The flare smoke was computed from the drop's random rotation while GeckoLib drew the model without
it, so the smoke rose about a block away from the crate. The model now turns with the drop and the
smoke comes out of the flare.

Version 2026.10.17 - built; not yet checked in game.


## Hotfix, 18 October 2026 (2026.10.17hotfix)

- **Clocks no longer roll digits that did not change.** Letters of a changing number were matched by
  their place in pixels, and the font has digits of different widths: on the centred match timer
  09 turning into 10 shifted the minutes by a fraction of a pixel, and the minutes rolled as if they
  had changed. Letters are now matched by their position from the ends of the string, and a kept
  letter that lands somewhere else slides there instead of rolling.
- **The HUD is smaller.** On 1920x1080 one HUD unit is now 3.25 screen pixels instead of 4, which
  gives the HUD more room and stops its elements from running into each other. Other resolutions scale
  from that.
- **The frost motion set no longer blacks out the world.** Minecraft remembers the last blend mode a
  shader applied and only updates that memory when a shader switches between opaque and blended. The
  frost blur pass is opaque, the composite after it is not standard, and with Distant Horizons and
  Embeddium nothing in the frame reset the memory again. The vanilla vignette relies on it, painted
  with the wrong blend and covered the world and the HUD in black until a restart. Every interface
  pass now leaves that memory on the vanilla standard mode, and the vignette is guarded on its own.
- **The frost exit pass returns the GL state exactly.** It now reads the bound framebuffers, viewport,
  unpack buffer, blend, cull and depth switches from GL itself, not from the Minecraft state cache,
  puts all of it back, and switches its blur off with a log line on any GL error.
- **A HUD size slider where it can be found.** It moved from Glass to the HUD elements group on the
  Interface tab and reads in percent. The base HUD unit on 1920x1080 is 3.25 screen pixels. Menus,
  /bc and customization follow the Minecraft GUI Scale setting and are not affected by it.
- **A dropped tile glides all the way into its slot.** It travels on a timed ease with no speed left at the
  end and hands over to the grid only once it sits exactly in place; before, it was handed over half a
  pixel early and visibly snapped at the end.
- **The selection plate in editor lists stays on its row while scrolling.** It follows the row's place
  in the list rather than on screen, so a scroll no longer drags it away and back.
- **Typing a number right after +/- works.** The click that opened the field also refocused the same row,
  and that refocus closed the field at once.
- **A carried tile no longer hops when it lands.** Its hover lift is handed over to the carry and its hover
  state cleared; before, the stale hover state lifted the tile by its hover rise the moment it landed.
- **Each preset card shows its own glass.** The cards are painted in two passes, the backdrop is captured
  between them, and each glass plate is drawn with its preset's own material, lens and shine, so the plate
  bends the two blobs of its card instead of the world behind the window. Each preview is rendered once
  into its own texture with its preset's full style, its own backdrop blur and mode included, so the
  previews no longer follow whichever preset is currently applied.
- **The outline of a chosen preset card is no longer cut** at the top and right edge of the gallery, and
  the transfer window's player tiles keep the same margin.
- **`screenProbe` now also logs GL state.** Every two seconds it writes the GL state at four points of
  the frame and names the HUD layer after which the centre pixel changed.

## Player list with server TPS, 24 October 2026

- **Tab opens the pack's own player list.** The vanilla list is replaced by a glass window at the top of
  the screen, built like the /bc screens. Players are grouped into cards by scoreboard team, each card in
  its team colour with the team name and a live head count; players without a team share one card, which
  is titled "Players" when the server has no teams at all, and spectators get their own dimmed card at the
  end. A card holds up to 20 rows per column and grows columns past that, the way the vanilla list does,
  and cards wrap to a new line when they no longer fit the screen. Each row has the player's head, name,
  the list objective's score when the server shows one (with a heart for health objectives), and the ping
  as five procedural bars with the number next to them, on the vanilla thresholds of 150, 300, 600 and
  1000 ms. Your own row is filled with your team colour, names carry the team prefix and suffix the way
  the vanilla list shows them (rank plugins live there), and spectators show no score, as in vanilla.
  The header and footer a server sends for the tab list are shown above and below. A list too wide for
  the screen narrows the name column first, as vanilla does, and a long name then scrolls in its box; a
  list too tall shrinks as a whole and lays out more cards per line. The window clears the depth the HUD
  left behind, so chat and item icons no longer poke through its glass, and the glass of the closing
  window keeps refracting the HUD under it.
- **Server TPS in the list.** A status strip under the header shows how many players are online, the
  server's TPS, the average tick time in milliseconds and your own ping. TPS is measured by the server
  against the wall clock over one second, not derived from the tick time: a server that falls behind
  runs ticks back to back, so a 40 ms tick does not mean 20 TPS. The window is stamped at the start of a tick, where
  ticks sit on the server's 50 ms grid, so a healthy server reads a flat 20.0 instead of wandering
  between 19.2 and 20. The server sends the reading to every player once a second. A singleplayer pause
  is dropped rather than reported as a collapse; a dedicated or LAN server cannot pause, so a freeze there
  reaches the players as the red number it is. A reading older than five seconds is shown as "-", and
  the switch between "-" and a number lands at once instead of rolling. The TPS dot, the tick
  time and the ping turn amber and then red as they degrade. All numbers roll digit by digit like the
  island timer.
- **It moves like a window.** The list appears with the motion set chosen in customization (light,
  sharpness, frost) through the same off-screen pass as the /bc screens. When Tab is released it stays
  hanging in the world where it was and leaves the same way the screens do: it burns, splinters or
  thaws, redrawn live, so its glass keeps answering the camera and its numbers keep going while it goes.
  With the screen animations turned off it fades. Rows slide to their new place when the order changes,
  a joining player fades in and rises, a leaving one fades out, and the window resizes on a glide.
- **Network protocol.** The battlecraft channel moved to version 6 for the TPS packet: the server and
  the clients have to be updated together.

Version 2026.10.24 - built; not yet checked in game.

## Hotfix, 24 October 2026 (2026.10.24hotfix)

- **The player list can be switched off.** Customization, Interface tab, HUD elements group: "Own player list". Off brings back the vanilla Tab list.
- **Server TPS can be hidden from players.** /bc, Game rules: "Server TPS in the player list". Off stops the server from measuring and sending TPS, and the list drops the TPS and tick chips, keeping players online and your own ping. On by default.

Version 2026.10.24hotfix - built; not yet checked in game.

## Match modes, score and time cap, 25 October 2026

- **Two match modes.** Main (with quarries) and Fast (capture only, quarries off for the match). Each mode is a preset with its own numbers: score per held point per minute, per kill, per destroyed armed SuperbWarfare vehicle or aircraft and per destroyed unarmed transport, a score target, a time cap and sudden death, quarries on or off, a starting kit and starting money. Both presets live with the world in `battlecraft/modes.json`; unknown keys in the file are kept, a broken file is set aside instead of overwritten.
- **Win by score.** A held capture point gives its team score every minute (the final point does not count), a kill of another team's player and a destroyed vehicle that an enemy drove give score too: an armed vehicle or aircraft 5 by default, a pickup, boat or wheelchair without a weapon 0. A team that reaches the target wins at once, the final point still ends the match on capture. At the time cap the leader wins; if the lead is smaller than the sudden death margin, the final point opens to both teams for a few minutes, and after that the score decides or the match is a draw. Defaults: Main 200 points and 75 minutes, Fast 100 points and 35 minutes, sudden death below a lead of 5 for 5 or 3 minutes. Every number can be set to 0 to switch that rule off.
- **The score lives with the match.** Mode snapshot, team scores, the scored minute and sudden death are written to `match.dat` with the phase and elapsed time, so a restart continues the same match with the same numbers; editing a preset mid-match does not change the running one. Switching the core off with `/bc toggle` mid-match closes the mode too: quarries come back and a forced final point closes. The time is the match clock the HUD shows, so the cap and the per-minute score do not drift from it.
- **Lobby vote.** The team select screen shows a tile per mode with its vote count, left and right of the Ready button, so the team columns keep their rows. A vote is a request the server checks (lobby phase, rate, lock). With no votes or a tie, the default mode set in /bc is used; an operator can lock the mode and turn the vote off.
- **HUD.** While a mode runs, the objective bar shows team scores (yours and the best rival) and the clock counts down to the cap or to the end of sudden death, which turns it red.
- **Starting kit and money.** Given once, after the start commands, to every player in a match team. Items picked from the inventory keep their tags and attachments; stacks above the item's stack size are split. Money goes through the wallet: with Account currency and reset on start it replaces the global start balance, otherwise it is credited. With Item currency only the money that fits in the inventory is given, and a kit entry that does not fit drops one stack at the feet; the rest goes to the server log. Item data longer than 4096 characters is refused when added, since the file would drop it on the next start.
- **Fast mode without quarries** switches the quarry module off for the duration of its match on top of the operator's module switch, which stays as it was; the modules page keeps showing the operator's choice. Quarry blocks stay unbreakable while quarries are off, by a mode or by the switch: before, a pickaxe broke the ore the vanilla way and the cell never came back.
- **/bc mode.** `vote <mode>` for everyone; for operators `active <mode>`, `lock <true|false>`, `<mode> set points|kills|vehicles|transport|target|cap|sudden_margin|sudden_minutes <n>`, `<mode> quarries <bool>`, `<mode> money <n>`, `<mode> kit add slot <n>|<item> [count]`, `<mode> kit <i> count|remove|move`, `<mode> kit clear`, `<mode> reset`. The new **Modes** studio in /bc edits the same: nodes per mode, the kit as tiles (drag to reorder, drop from the shelf at the place it should take, select several to remove them at once), the numbers in the inspector.
- **Network protocol.** battlecraft channel 7, capturepoints channel 4: update the server together with the clients.

Version 2026.10.25 - built; not yet checked in game.

## Hotfix, 25 October 2026 (2026.10.25hotfix)

- **Why the match ended.** Every ending goes through one place and shows a banner: the winner (or draw, or match stopped), the reason (final point captured, first to the score target, score leader at the time cap, final point taken in sudden death, sudden death ran out, a team surrendered, an operator stopped the match) and the final score, for example `Red 143 : 120 Blue`. Surrender and an operator stop used to end the match without any banner.
- **Sudden death is visible.** When it starts, a banner in the alert tone says that the final point is open to both teams and for how long, with the current score.
- **Score per point.** Every capture point has its own score per minute: by mode (the default, takes the number from the match mode) or 0 to 10. `/bc` - Points - Match score, or `/capturepoint setscore "<point>" <mode|0-10>`. The final point gives no score, it ends the match.
- **Point window on the big map.** Hovering over a point on the map opens a small window next to its icon: owner, role and capture time, score per minute, income (amount, interval and payout), capture reward and buff. It comes and goes with the motion set chosen in customization (light, frost, shatter). The window life is shared with the color window (`UiWindowMotion`).
- **Bulk edits land at once.** A studio sends a batch of edits in a row with one snapshot request at the end, and repeats the request after 4 ticks: the server answers a snapshot request at most once per 3 ticks, so before only the first of several removals showed up and the rest came a second later. Fixed for modes, loot and caches, shop, selling, crafting and the hub.
- **Attachments in the starting kit.** A gun in a mode kit opens the same workbench as loot and shop, from the tile menu or the inspector row; by command `/bc mode <mode> kit <i> attach "<attachment>"` and `detach <slot>`.
- **Network protocol.** capturepoints channel 5: update the server together with the clients.

Version 2026.10.25hotfix - built; not yet checked in game.

## Match rules for players, 25 October 2026 (v3)

- **Match rules screen.** Every player can open it from the pause menu (the button takes the place of the two vanilla feedback links), from the team select screen (top right) and from `/bc`. It is a read-only studio: modes, craft bans and game rules on the left, tiles in the middle, numbers and text on the right; search filters the tiles and the rules.
- **Mode.** Both modes, with the one that runs now (or the default one in the lobby) marked: how to win in words, the score target, the time cap, sudden death, score per point, kill, combat vehicle and transport, quarries, starting money and the starting kit as tiles. Under the generated text goes the operator's own description of the mode: `/bc` - Modes - Description for players, or `/bc mode <mode> describe <text>` (up to 200 characters, `describe` alone removes it; the studio field is sent after a pause in typing).
- **Craft bans.** Banned items as tiles per phase (always, in a match, in the lobby), each with when it applies and whether it applies right now. When an operator changes the bans, every player gets one toast that keeps counting while it is shown (a batch of edits is one toast), with the names, and the new tiles are marked until their phase is opened. During a match the mode page shows the numbers of the running match, not later edits of the preset.
- **Game rules.** The server rules in the same groups as the operator's game rules studio, on or off, with the explanation on hover.
- **Network.** No protocol change: the rules come through the menu channel, so an old client simply does not have the screen.

Version 2026.10.25v3 - built; not yet checked in game.

## Point bases, 26 October 2026

- **A capture point can be a base.** An operator marks an ordinary point as a base: `/bc` - Points - point - Point base, or `/capturepoint setbase "<point>" true`. While a team holds it, the point works as one more base of that team. The final point cannot be a base.
- **Respawn at a point base.** The death screen shows a button per point base of your team under the vanilla ones (in two columns when they do not fit); they wake up together with the vanilla Respawn button. The vanilla button still leads to the home base. The server checks the choice at the moment of respawn: if the point was lost while the death screen was open, the player respawns at home. The choice goes by its own packet, so it works with the chat hidden too.
- **Travel between bases.** The shop of an own base has a Travel button at the bottom of the section column; with the shop at point bases switched off, ALT on an own point base opens the travel window directly. One end of the trip is always a point base: from home to a point, from a point home or to another point. Pick a base, then stand still for the channel time (5 s by default): moving more than 1.5 blocks, any hit (even one that immortality after respawn absorbs), a knockdown or entering combat breaks it. Travel is refused from outside an own base and when either base was lost during the channel; a vehicle stays behind. Travel home lands at the base spawn anchor, as a respawn does. After arrival a cooldown starts (60 s by default). The countdown, refusals and arrival come as toasts (above the hotbar with toasts off), so they reach players with the chat hidden too. By command `/battlecraft travel <base>`.
- **Shop at a point base.** ALT on an own point base opens the shop with the team treasury, the HUD shows the shop prompt there and no longer offers to capture an own point. The server now also checks the owner of a shop zone: a player trades in an own or a neutral shop, never in an enemy one.
- **Rules.** Respawn, travel and shop at point bases are switched on and off separately, with the channel (1-30 s) and the cooldown (0-600 s): `/bc` - Points - common section - Point bases, or `/capturepoint bases respawn|travel|shop <bool>` and `/capturepoint bases channel|cooldown <seconds>`. All three are on by default and do nothing until a point is marked as a base. The rules are saved with the points in `points.dat`.
- **Network protocol.** battlecraft channel 8: update the server together with the clients.

Version 2026.10.26 - built; not yet checked in game.

## Dragged cards, 25 December 2026 (v3)

In `/bc`, the lens and highlights stay inside the dragged card. Nearby text stays in place. Dragging a single card no longer adds a group selection outline or checkmark. Protocol 9 is unchanged.

## Glass, parkour and media fixes, 25 December 2026 (hotfix)

- In `/bc`, every navigation row keeps its background as the highlight moves. A lifted tile bends the text and icons on both sides of its rim in Liquid dimmed and the two clear presets. The underlying buttons keep their positions.
- Gallery thumbnails and the large preview now use separate textures. They read the same glass settings as the applied preset, including saved overrides. A HUD-only preset keeps the current glass.
- With the parkour weapon rule enabled, hanging from a ledge or bar keeps the weapon holstered for the entire hold. The server checks TaCZ and SuperbWarfare firing while the player's hands are busy.
- The island follows short lyric lines more closely and resets text scrolling after seeking. Small timing corrections no longer move the highlight backwards.

BattleCraft still uses protocol 9. Update the server and clients for both sides of the parkour fix. The modpacks and world are unchanged.

## Liquid Glass on the HUD, 25 December 2026

- Compact panels show a stronger bend around the score, island and notifications. The coordinate label uses the map beneath it.
- Switches and sliders ease into transparency and back. The two switch labels fade in sequence. Clicking a slider label leaves the thumb at rest.
- BattleCraft protocol 9 is unchanged from 24 December. The update only changes the interface. The modpacks and world are unchanged.

The interface was checked in a local Forge 47.4.22 client with simulated match data, GUI scales 2 and 3, and a resource reload. Full modpack and live multiplayer testing remain open.

## Gameplay and interface update, 24 December 2026

The previous release introduced BattleCraft protocol 9, persistent vehicle quotas, rewards for ending streaks, team-specific map caches and new glass presets. [Read the 24 December release notes](https://github.com/pers1k1/BattleCraft-mod/releases/tag/v2026.12.24) for the upgrade details.

## Releases

The launcher installs the jar from this repository automatically: `battlecraft_mod_version.txt`
in [pers1k1/vrsns](https://github.com/pers1k1/vrsns) names the version, and the launcher pulls
`battlecraft-<version>-all.jar` from the matching `v<version>` release here. Release tags use
`vyyyy.MM.dd` with leading zeroes. Same-day updates append `hotfix`, then `v3`, `v4` and so on.
The `mod_version` in `gradle.properties` must match the part after the leading `v`
character for character - the jar is named from it, and any difference leaves the launcher with a
download that does not exist. The pre-alpha marking lives in the in-game version line, the release
title and the changelog, never in the version itself.

## License and attribution

Released under the [GNU Affero General Public License v3.0](LICENSE) with the
attribution terms in [NOTICE](NOTICE). Any fork or derivative work must publish
its complete source under the same license and keep a visible credit to the
author - pers1k1, https://github.com/pers1k1. Closed-source derivatives and
builds with the attribution stripped out are not permitted.

Typefaces shipped in the jar are under the SIL Open Font License 1.1; the
notices are in [licenses/](licenses).
