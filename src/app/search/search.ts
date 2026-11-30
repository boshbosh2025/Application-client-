import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Friend {
  id: number;
  name: string;
  role: string;
  city: string;
  initials: string;
  online: boolean;
  isFriend: boolean;
}

@Component({
  selector: 'app-search',
  imports: [FormsModule],
  templateUrl: './search.html',
  styleUrl: './search.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Search {
  readonly searchTerm = signal('');
  readonly filter = signal<'all' | 'online' | 'friends'>('all');

  readonly friends = signal<Friend[]>([
    {
      id: 1,
      name: 'Ameni Ben Ali',
      role: 'Experte Angular',
      city: 'Tunis',
      initials: 'AB',
      online: true,
      isFriend: true,
    },
    {
      id: 2,
      name: 'Ahmed Trabelsi',
      role: 'Développeur Full Stack',
      city: 'Sousse',
      initials: 'AT',
      online: false,
      isFriend: true,
    },
    {
      id: 3,
      name: 'Sarra Mansour',
      role: 'Designer UX/UI',
      city: 'Nabeul',
      initials: 'SM',
      online: true,
      isFriend: false,
    },
    {
      id: 4,
      name: 'Youssef Gharbi',
      role: 'Développeur Backend',
      city: 'Sfax',
      initials: 'YG',
      online: false,
      isFriend: true,
    },
  ]);

  readonly filteredFriends = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    const filter = this.filter();

    return this.friends().filter((friend) => {
      const matchesSearch =
        !term ||
        friend.name.toLowerCase().includes(term) ||
        friend.role.toLowerCase().includes(term) ||
        friend.city.toLowerCase().includes(term);

      const matchesFilter =
        filter === 'all' ||
        (filter === 'online' && friend.online) ||
        (filter === 'friends' && friend.isFriend);

      return matchesSearch && matchesFilter;
    });
  });

  setFilter(filter: 'all' | 'online' | 'friends'): void {
    this.filter.set(filter);
  }

  toggleFriend(friendId: number): void {
    this.friends.update((friends) =>
      friends.map((friend) =>
        friend.id === friendId
          ? { ...friend, isFriend: !friend.isFriend }
          : friend,
      ),
    );
  }
}
