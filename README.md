<div align="center">

<img src="logo.png" width="400">

[![License: MIT](https://img.shields.io/badge/License-MIT-red.svg)](https://mit-license.org)
![Works On](https://img.shields.io/badge/works_on-my_machine-red)

</div>

---

## What is AuthServer
AuthServer is MCAuth's Authentication Server. It's written in [Minestom](https://minestom.net), which is a minimal Minecraft server, where I have to implement the functionality that I want, like player joining, lightning etc. We use (or currently will) this server to authenticate our users for our website. The older server has been archived, and should only be used until this server gets finished.

## Why is AuthServer needed
When you log into our website with your Minecraft account, you join a server. Before, that server would log you in instantly. This version loads a world with a button to decline logging in, which is a multi-month project in go, which was used for the old server. This version is able to load worlds, and interfaces for multiple versions.

## License
This project is licensed under the [MIT License](https://mit-license.org).

## Contribution
AI slop contributions are not welcome for this project! To set it up for yourself, you need to clone the server via `git clone https://github.com/MCAuth-net/AuthServer`, and run `gradle clean run`. That should start up a local Minecraft server, which you can join by connecting to `localhost`. Help with translation is always welcome!