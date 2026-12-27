/*
 * This file is part of LiquidLauncher (https://github.com/CCBlueX/LiquidLauncher)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidLauncher is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * LiquidLauncher is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with LiquidLauncher. If not, see <https://www.gnu.org/licenses/>.
 */
use std::sync::{LazyLock, Mutex};

use directories::ProjectDirs;
use liquidbounce::builds::KeptBuild;

use crate::runner::RunnerInstances;

pub mod commands;
pub mod effects;
pub mod options;
pub mod runner;
pub mod webview;

pub static LAUNCHER_DIRECTORY: LazyLock<ProjectDirs> = LazyLock::new(|| {
    let own = ProjectDirs::from("ru", "Morozilka", "Morozilka-Client").expect("no application directory");

    // Morozilka Client replaces a LiquidLauncher install in place: until it has options of its own,
    // it keeps using that install's directories, so accounts, settings, mods and game files stay.
    match ProjectDirs::from("net", "CCBlueX", "LiquidLauncher") {
        Some(replaced)
            if !own.config_dir().join("options.json").exists()
                && replaced.config_dir().join("options.json").exists() =>
        {
            replaced
        }
        _ => own,
    }
});

#[derive(Default)]
pub struct AppState {
    pub runner_instances: RunnerInstances,
    /// The build that launches, as fetched last.
    pub build: KeptBuild,
}

impl AppState {
    pub fn new() -> Self {
        Self {
            runner_instances: RunnerInstances::default(),
            build: Mutex::new(None),
        }
    }
}
