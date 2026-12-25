// Optional Playwright check of the shipped, standalone HTML file in a fresh offline profile.
const { chromium } = require("playwright");
const assert = require("node:assert/strict");
const { pathToFileURL } = require("node:url");
const { resolve } = require("node:path");

async function run(browser) {
    const page = await browser.newPage({viewport: {width: 1440, height: 932}, hasTouch: true});
    const errors = [];
    page.on("pageerror", e => errors.push(e.message));
    await page.clock.setFixedTime(new Date("2026-12-25T12:00:00Z"));
    await page.context().setOffline(true);
    await page.goto(pathToFileURL(resolve(__dirname, "../play/PocketKaiju.html")).href);
    const key = k => page.keyboard.press(k);
    const read = () => page.evaluate(() => readGame().split("|"));
    const tap = (x,y) => page.touchscreen.tap(432+x*2,y*2);
    const walk = async route => {
        for (const c of route) await key({U:"w", D:"s", L:"a", R:"d"}[c]);
    };
    const cases = [
        ["031250","LUULLLDLLDDDD"], ["161251","DDLLLDLLDL"],
        ["201252","LLUUULULU"], ["301253","DDDDDDRRR"],
        ["431254","URUURRRRRUUU"], ["471255","RRUUUUUU"]
    ];
    for (const [i,[code,route]] of cases.entries()) {
        await key("c");
        for (const digit of code) await key(digit);
        await key("Enter");
        await key("Enter");
        assert.equal((await read())[3],code);
        await walk(route);
        assert.equal((await read())[6].split(",")[i],"3",code);
        await key("m");
    }
    await tap(110,362);
    assert.equal((await read())[4],"20261225");
    assert.equal((await read())[3],"159039");
    await walk("RRRRRDDLDLLLLDDRRRR");
    assert.equal((await read())[7],"20261225:3:19");
    await page.reload();
    await key("z");
    assert.equal((await read())[2].length,18);
    await key("r");
    await key("Enter");
    assert.equal((await read())[2],"");
    await tap(36,85);
    await tap(144,125); // Ember
    await tap(67,417);  // Classic
    await tap(130,185); // Dockside
    assert.equal((await read())[5],"1");
    await tap(32,394);
    await tap(64,285);
    assert.equal((await read())[2],"4");
    await page.reload();
    await key("z");
    await page.mouse.move(680,440);
    await page.mouse.down();
    await page.mouse.move(765,440);
    await page.mouse.move(680,440);
    await page.mouse.up();
    assert.equal((await read())[2],"");
    await page.setViewportSize({width:390,height:844});
    await page.waitForTimeout(100);
    await key("m");
    await key("3");
    await key("m");
    await key("1");
    await walk("UUUUURRRRR");
    const final = await read();
    assert.equal(final[5],"2");
    assert.equal(final[0],"3,0,0");
    assert.equal(final[6],"3,3,3,3,3,3");
    assert.equal(final[7],"20261225:3:19");
    const sanctuary = async () => (await read())[13].split(":");
    assert.equal((await sanctuary())[1].split(",").length,8);
    await page.reload();
    assert.deepEqual(await read(),final);
    await key("m");
    await key("e");
    await key("Enter");
    assert.equal((await read())[11],"1");
    assert.equal((await read())[10].split(":")[1],"2"); // Bubbles

    // Replay a known journey using the same directions as the JVM tests.
    const fixture = final.slice();
    fixture[10] = "3047:0:3::0:0:";
    fixture[11] = "1";
    await page.evaluate(save => writeGame(save),fixture.join("|"));
    await page.setViewportSize({width:1440,height:932});
    await page.reload();
    const trip = [
        "RUUUUUURR","DDDDDDDLL","RRDRRRDDRD","DDLLLDLLDDLD","LUUUUURRRRULRURR",
        "ULLLLUUURRUULLLL","RRRRUURRURU","RRRUURRUUURU","DDDRDRRRRDDD","URRRLRRLRRRRUURUUU"
    ];
    for (const [i,route] of trip.entries()) {
        await walk(route);
        const cleared = await read();
        assert.equal(cleared[8],String(i+1),"Expedition city "+(i+1));
        if (i===4) {
            await key("m");
            await key("d");
            assert.equal((await read())[11],"0");
            await page.reload();
            await key("m");
            await key("e");
            await key("Enter");
            assert.equal((await read())[10],cleared[10]);
            await tap(140,182); // choose the first card on a restored upgrade screen
        } else if (i<9) await key("1");
        if (i<9) assert.equal((await read())[10].split(":")[3].length,i+1);
    }
    await key("Enter");
    await key("ArrowLeft");
    await key("c");
    await key("c");
    await key("Enter");
    const veteran = await read();
    assert.deepEqual(veteran[10].split(":").slice(1),["3","2","","0","0",""]);
    assert.equal(veteran[9],"2"); // Crown
    assert.equal(veteran[7],final[7]);
    assert.equal(veteran[6],final[6]);
    assert.equal(veteran[0],final[0]);
    const parked = veteran[10];
    assert.equal((await sanctuary())[1].split(",").length,18);
    await key("m");
    await tap(218,366); // Sanctuary from the menu
    assert.equal((await read())[14],"1");
    await tap(106,266); // Album
    await tap(29,300);  // first resident
    assert.equal((await sanctuary())[6],"0");
    await tap(68,428);  // Play
    await tap(208,428); // Grow up
    assert.deepEqual((await sanctuary()).slice(2,4),["1","1"]);
    await tap(174,266); // Build
    await tap(72,346);  // Sunflowers
    await tap(143,430);
    assert.equal((await sanctuary())[7],"0,5,1");
    await tap(244,266); // Awards
    await page.reload();
    assert.equal((await sanctuary())[7],"0,5,1");
    await key("1");
    await key("Enter"); // Team up
    assert.equal((await sanctuary())[5],"0");
    await key("Enter");
    assert.ok((await read())[3]);
    assert.equal((await read())[10],parked);
    await key("m");
    await key("e");
    await key("Enter");
    assert.equal((await read())[10],parked);
    assert.equal((await read())[11],"1");
    assert.deepEqual(errors,[]);
    console.log("Offline checks passed for six goals, daily, classic, Expedition, Sanctuary, adult play and saves.");
}

(async () => {
    const browser = await chromium.launch({channel: process.env.BROWSER_CHANNEL || "chrome"});
    try { await run(browser); } finally { await browser.close(); }
})().catch(e => { console.error(e); process.exitCode = 1; });
