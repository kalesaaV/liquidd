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

//! Finds the Morozilka Client jar built from `liquidbounce-src`. The game starts with it in place of the
//! LiquidBounce release that the launch manifest names.

use std::env;
use std::path::{Path, PathBuf};
use std::time::SystemTime;

use anyhow::{bail, ensure, Result};

use crate::fabric;

/// The manifest's mod that the jar replaces.
pub const CLIENT_MOD: &str = "LiquidBounce";
/// Names a jar to use before any other.
pub const JAR_VARIABLE: &str = "MOROZILKA_CLIENT_JAR";

const BUILD_OUTPUT: &str = "liquidbounce-src/build/libs";

/// The folder in the data directory for a jar on computers without the sources.
pub fn directory(data: &Path) -> PathBuf {
    data.join("client")
}

/// The jar to start the game with: [`JAR_VARIABLE`], then the newest jar in [`directory`], then the newest one
/// built in a source tree around the launcher or the working directory.
pub fn find(data: &Path) -> Result<PathBuf> {
    if let Some(jar) = env::var_os(JAR_VARIABLE).filter(|value| !value.is_empty()) {
        let jar = PathBuf::from(jar);
        ensure!(jar.is_file(), "{JAR_VARIABLE} points to {}, which is not a file", jar.display());
        return Ok(jar);
    }

    let starts = [env::current_exe().ok(), env::current_dir().ok()];
    match find_in(data, starts.into_iter().flatten()) {
        Some(jar) => Ok(jar),
        None => bail!(
            "The Morozilka Client jar was not found. Build it with `./gradlew build` in liquidbounce-src, or put \
             it into {}",
            directory(data).display()
        ),
    }
}

/// Fails when the jar names Minecraft versions and `mc_version` is not among them.
pub async fn ensure_supports(jar: &Path, mc_version: &str) -> Result<()> {
    let Some(constraints) = fabric::read_jar_constraints(jar).await? else {
        bail!("{} is not a Fabric mod", jar.display());
    };
    ensure!(
        constraints.satisfies_minecraft(mc_version),
        "{} does not support Minecraft {mc_version}, only {}. Choose a build for that version in the launcher",
        jar.display(),
        constraints.minecraft_depends.concat().join(" or ")
    );
    Ok(())
}

fn find_in(data: &Path, starts: impl Iterator<Item = PathBuf>) -> Option<PathBuf> {
    newest_jar(&directory(data)).or_else(|| {
        starts
            .flat_map(|start| start.ancestors().map(Path::to_path_buf).collect::<Vec<_>>())
            .find_map(|folder| newest_jar(&folder.join(BUILD_OUTPUT)))
    })
}

fn newest_jar(folder: &Path) -> Option<PathBuf> {
    folder
        .read_dir()
        .ok()?
        .flatten()
        .map(|entry| entry.path())
        .filter(|path| is_client_jar(path))
        .max_by_key(|path| {
            path.metadata()
                .and_then(|metadata| metadata.modified())
                .unwrap_or(SystemTime::UNIX_EPOCH)
        })
}

fn is_client_jar(path: &Path) -> bool {
    let is_jar = path.extension().is_some_and(|extension| extension.eq_ignore_ascii_case("jar"));
    let is_extra = path
        .file_stem()
        .and_then(|name| name.to_str())
        .is_none_or(|name| ["-sources", "-javadoc", "-dev"].iter().any(|suffix| name.ends_with(suffix)));
    is_jar && !is_extra && path.is_file()
}

#[cfg(test)]
mod tests {
    use std::fs::{self, File};
    use std::time::Duration;

    use tempfile::TempDir;

    use super::*;

    fn jar(folder: &Path, name: &str, age: u64) -> PathBuf {
        fs::create_dir_all(folder).unwrap();
        let path = folder.join(name);
        let modified = SystemTime::UNIX_EPOCH + Duration::from_secs(1_000_000 - age);
        File::create(&path).unwrap().set_modified(modified).unwrap();
        path
    }

    #[test]
    fn finds_the_newest_build_above_the_launcher() {
        let root = TempDir::new().unwrap();
        let libs = root.path().join(BUILD_OUTPUT);
        jar(&libs, "liquidbounce-0.43.0.jar", 50);
        let newest = jar(&libs, "liquidbounce-0.43.1.jar", 10);
        jar(&libs, "liquidbounce-0.43.1-sources.jar", 0);

        let launcher = root.path().join("morozilka-launcher/target/debug/morozilka-client");
        let found = find_in(&root.path().join("data"), [launcher].into_iter());
        assert_eq!(found, Some(newest));
    }

    #[test]
    fn a_jar_in_the_data_directory_wins_over_a_build() {
        let root = TempDir::new().unwrap();
        let data = root.path().join("data");
        jar(&root.path().join(BUILD_OUTPUT), "liquidbounce.jar", 0);
        let placed = jar(&directory(&data), "morozilka.jar", 100);

        assert_eq!(find_in(&data, [root.path().to_path_buf()].into_iter()), Some(placed));
    }

    #[test]
    fn finds_nothing_without_a_jar() {
        let root = TempDir::new().unwrap();
        jar(&root.path().join(BUILD_OUTPUT), "liquidbounce-sources.jar", 0);

        assert_eq!(find_in(&root.path().join("data"), [root.path().to_path_buf()].into_iter()), None);
    }
}
