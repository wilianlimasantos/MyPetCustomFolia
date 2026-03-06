/*
 * This file is part of MyPet
 *
 * Copyright © 2011-2019 Keyle
 * MyPet is licensed under the GNU Lesser General Public License.
 *
 * MyPet is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MyPet is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package de.Keyle.MyPet.api.repository;

import de.Keyle.MyPet.MyPetApi;
import de.Keyle.MyPet.api.util.FoliaLib;
import org.bukkit.plugin.Plugin;

public abstract class RepositoryCallback<T> implements Runnable {
    T value;

    public void setValue(T value) {
        this.value = value;
    }

    @Override
    public void run() {
        callback(value);
    }

    public abstract void callback(T value);

    public void run(T value) {
        setValue(value);
        callback(value);
    }

    public synchronized void runTask(Plugin plugin, T value) {
        this.setValue(value);
        FoliaLib.runSync(plugin, this);
    }

    public synchronized void runTask(Plugin plugin) {
        FoliaLib.runSync(plugin, this);
    }

    public synchronized void runTask(T value) {
        this.setValue(value);
        FoliaLib.runSync(MyPetApi.getPlugin(), this);
    }

    public synchronized void runTaskAsynchronously(Plugin plugin, T value) {
        this.setValue(value);
        FoliaLib.runAsync(plugin, this);
    }

    public synchronized void runTaskAsynchronously(Plugin plugin) {
        FoliaLib.runAsync(plugin, this);
    }

    public synchronized void runTaskAsynchronously(T value) {
        this.setValue(value);
        FoliaLib.runAsync(MyPetApi.getPlugin(), this);
    }

    public synchronized void runTaskLater(Plugin plugin, long delay, T value) {
        this.setValue(value);
        FoliaLib.runLater(plugin, this, delay);
    }

    public synchronized void runTaskLater(long delay, T value) {
        this.setValue(value);
        FoliaLib.runLater(MyPetApi.getPlugin(), this, delay);
    }

    public synchronized void runTaskLaterAsynchronously(Plugin plugin, long delay, T value) {
        this.setValue(value);
        FoliaLib.runLaterAsync(plugin, this, delay);
    }

    public synchronized void runTaskLaterAsynchronously(long delay, T value) {
        this.setValue(value);
        FoliaLib.runLaterAsync(MyPetApi.getPlugin(), this, delay);
    }

    public synchronized void runTaskTimer(Plugin plugin, long delay, long period, T value) {
        this.setValue(value);
        FoliaLib.runTimer(plugin, this, delay, period);
    }

    public synchronized void runTaskTimer(long delay, long period, T value) {
        this.setValue(value);
        FoliaLib.runTimer(MyPetApi.getPlugin(), this, delay, period);
    }

    public synchronized void runTaskTimerAsynchronously(Plugin plugin, long delay, long period, T value) {
        this.setValue(value);
        FoliaLib.runTimerAsync(plugin, this, delay, period);
    }

    public synchronized void runTaskTimerAsynchronously(long delay, long period, T value) {
        this.setValue(value);
        FoliaLib.runTimerAsync(MyPetApi.getPlugin(), this, delay, period);
    }
}