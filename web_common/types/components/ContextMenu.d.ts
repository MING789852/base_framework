declare interface MenuItem {
    name: string;
    action: () => void;
    disabled?: boolean;
    divider?: boolean;
    icon?: string;
}