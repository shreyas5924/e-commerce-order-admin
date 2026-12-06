/*
 * Purpose: Top navigation bar connecting all main routes (Dashboard, Categories, Products, Customers, Orders).
 * Works with: app.html, app.routes.ts, and Bootstrap CSS (uses a signal to toggle the mobile menu without Bootstrap JS).
 */
import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

// @Component defines a standalone Angular component with OnPush change detection.
@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Navbar {
  // signal() holds reactive state so zoneless Angular updates the mobile menu automatically.
  menuOpen = signal(false);

  /**
   * Opens or closes the mobile navigation menu when the staff user taps the hamburger button.
   */
  toggleMenu(): void {
    this.menuOpen.set(!this.menuOpen());
  }

  /**
   * Collapses the mobile navigation menu after a navigation link is clicked.
   */
  closeMenu(): void {
    this.menuOpen.set(false);
  }
}
