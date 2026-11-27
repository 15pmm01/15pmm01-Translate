# 15pmm01 Translate

A Java ME MIDlet based on nnproject Translate 2.2.0 by Arman Jussupgaliyev (shinovon). This fork uses the original eSWT interface on supported Symbian phones and falls back to MIDP LCDUI on other devices. The server is set in the manifest's `Translate-Proxy-URL` property. The original MIT notice is included in both the source and the JAR.

The 15pmm01 edition is maintained by Petar Marinov. [15pmm01 website](http://15pmm01.com/) · [15pmm01 on GitHub](https://github.com/15pmm01)

[Upstream 2.2.0](https://github.com/shinovon/BingTranslateSWT/tree/v2.2.0)

## Build

On Linux, run `./build-vps.sh` with a Java runtime, Git, curl, unzip, and sha256sum installed. It downloads and verifies the pinned Java ME build dependencies.

To build with local copies of ECJ 4.6.1, ProGuard 6.2.2, the CLDC 1.1 and MIDP 2.0 API JARs, and a checkout of the pinned [Symbian Java Runtime source](https://github.com/SymbianSource/oss.FCL.sf.app.JRT/tree/0822c2dcfb807a245ec84ab06006b59df7aedab6), run the following command.

```sh
./build.sh /path/to/ecj.jar /path/to/proguard.jar /path/to/cldcapi11.jar /path/to/midpapi20.jar /path/to/symbian-jrt
```

The script compiles against the Java ME and Symbian eSWT APIs and uses ProGuard to generate CLDC stack maps. The phone provides the eSWT implementation. The output is `15pmm01-Translate.jar`.

## Download

In addition to the releases here on Github, this app can be downloaded from the 15pmm01 Archive directly from vintage phones: http://archive.15pmm01.com/search/?q=15pmm01-Translate&type=j2me

## AI assistance disclosure

This maintained revival was developed with substantial assistance from
OpenAI's ChatGPT and Codex, including work on code, tests, documentation, and
deployment guidance. The maintainer directed the work, reviewed the changes,
and performed automated and real-server testing. The maintainer remains
responsible for the published project.
