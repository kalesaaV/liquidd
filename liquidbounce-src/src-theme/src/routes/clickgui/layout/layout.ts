import type {GroupedModules, InputBind, Module} from "../../../integration/types";

export interface Category {
    name: string;
    icon: string;
    enabled: number | null;
}

export const SETTINGS = "Settings";

export interface LayoutProps {
    categories: Category[];
    groupedModules: GroupedModules;
    activeCategory: string | null;
    searching: boolean;
    visibleModules: Module[];
    columns: Module[][];
    selectedModule: Module | undefined;
    query: string;
    searchInput: HTMLInputElement | undefined;
    onselect: (category: string) => void;
    onsearchkeydown: (event: KeyboardEvent) => void;
    onbindchange: (module: Module, keyBind: InputBind) => void;
}
