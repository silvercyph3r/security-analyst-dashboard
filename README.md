<p align="center"><img src=".github/logo.png" width="460" alt="Security Analyst Dashboard"></p>

The Security Analyst Dashboard shows which known attacks could apply to a cyber-physical system while it is still a model on paper. You see the parts of the system, how an attacker could reach them, the weaknesses that match each part, and which mission goals are at stake.

![The dashboard with an unmanned aircraft system on the left and the attacks that mention GPS on the right](.github/screenshot.png)

## Start

You need Java 8 or later.

```
git clone https://github.com/silvercyph3r/security-analyst-dashboard
cd security-analyst-dashboard
./gradlew run
```

On Windows, use `gradlew.bat run`.

It opens with the authors' own example: an unmanned aircraft system, and the 228 attack patterns (CAPEC), 391 weaknesses (CWE) and 6,495 vulnerabilities (CVE) they found for it.

To get one file you can copy to another computer, run `./gradlew jar`. Then `java -jar build/libs/SecurityAnalystDashboard.jar` works from any folder.

## What you are looking at

- **Left:** the parts of the system and how they talk to each other. **Attack Surface** adds the ways in from outside, in red.
- **Attack Vector Space:** the attacks that apply. Red is an attack pattern, blue a weakness, orange a vulnerability. Larger dots are connected to more of the others. Vulnerabilities are hidden until you choose **Filter > Show CVEs**, because there are thousands.
- **Attack Vector Tree:** the same attacks as a list. Open one to see what it is related to.
- **Specifications:** what the system is for, what it must do, and which parts that depends on.
- **Bucket** (in the **View** menu): attacks you have set aside to look into. You can export them as a spreadsheet.

| Key | What it does |
| --- | --- |
| Ctrl+G | Select everything related to the selected attacks |
| Ctrl+B | Add the selected attacks to the bucket |
| Ctrl+I | Show details of the selected attack |
| Ctrl+F | Freeze or unfreeze the automatic layout |
| Ctrl+S, Ctrl+L | Save and load the positions of the selected graph |
| Ctrl+E | Export the selected graph as GraphML |
| Delete | Clear the selection, or remove ticked entries from the bucket |

## Use your own system

**File > Load** opens a system model, and optionally a specification model. Both are GraphML files, which most modelling tools can export. The files in [`data`](data) show the format.

Each part of the system can have these attributes:

| Attribute | Meaning |
| --- | --- |
| Entry Points | How outside devices reach it |
| Software, Firmware, Operating System | What it runs |
| Device | What it is |
| Communication | On a connection: the protocol it uses |

Each node of a specification has a `Type` (`Mission`, `Function` or `Structure`) and a `Description`.

## Find attacks for your own system

The search itself is done by a separate program, [cybok-cli](https://github.com/bakirtzisg/cybok-cli). It is no longer maintained. Its update step also fails now, because [NVD removed the vulnerability feeds it downloads](https://www.nist.gov/itl/nvd) in August 2025. So this works if you already have a copy with a search index:

- Put it in a folder called `cybok` next to the application, or start with `-DCYBOK_INSTALL=/path/to/cybok-cli`. Then press **Perform Analysis**.
- Or run it on another computer with `-o NAME`, and open `NAME_full_analysis.csv` with **File > Open Results**.

## What this fork changes

The original is [bakirtzisg/security-analyst-dashboard](https://github.com/bakirtzisg/security-analyst-dashboard), which its authors have archived. It needed Java 8 and would not start without cybok-cli. This version:

- runs on Java 8 and later, and on its own
- opens with the authors' example and results
- lays out specification models whichever way their arrows point. The one in this repository used to crash it
- reads results in full. Quoted text used to lose its last character
- has tests

## Tests

`./gradlew test`

One test opens the whole application, and is skipped on a computer without a display.

## About the research

Georgios Bakirtzis, Brandon Simon, Cody Fleming, and Carl Elks, "Looking for a Black Cat in a Dark Room: Security Visualization for Cyber-Physical System Design and Analysis," [IEEE VizSec 2018](https://vizsec.org/vizsec2018/) ([proceedings](https://ieeexplore.ieee.org/document/8709187), [preprint](https://arxiv.org/abs/1808.08081), [talk](https://vimeo.com/308133381))

Georgios Bakirtzis, Garrett Ward, Christopher Deloglos, Carl Elks, Barry Horowitz, and Cody Fleming, "Fundamental Challenges of Cyber-Physical Systems Security Modeling," [IEEE/IFIP DSN 2020](https://dsn2020.webs.upv.es/) ([proceedings](https://ieeexplore.ieee.org/document/9159140), [preprint](https://arxiv.org/abs/2005.00043))

Georgios Bakirtzis, Bryan T. Carter, Carl R. Elks, and Cody H. Fleming, "A Model-Based Approach to Security Analysis for Cyber-Physical Systems," [IEEE SysCon 2018](http://2018.ieeesyscon.org/) ([proceedings](https://ieeexplore.ieee.org/abstract/document/8369518), [preprint](https://arxiv.org/abs/1710.11442))

## Authors and licence

Written by Georgios Bakirtzis ([bakirtzis.net](http://bakirtzis.net)) and Brandon Simon. BSD 3-Clause, copyright 2018 Virginia Commonwealth University, Georgios Bakirtzis and Brandon Simon: see [LICENSE](LICENSE).

It includes [GraphStream](https://graphstream-project.org) 1.3 (LGPL 3 or CeCILL-C) and the [Fira Sans](https://github.com/mozilla/Fira) typeface (SIL Open Font License).
