import {
  Database,
  FileSpreadsheet,
  FolderOpen,
  History,
  Lock,
  Menu,
  RefreshCw,
  Shield,
  Upload,
  Users,
} from "lucide-react";
import type { ScreenDefinition } from "../screens";

const iconMap = {
  users: Users,
  folder: FolderOpen,
  shield: Shield,
  menu: Menu,
  database: Database,
  upload: Upload,
  fileSpreadsheet: FileSpreadsheet,
  lock: Lock,
  history: History,
  refresh: RefreshCw,
};

export function ScreenIcon({
  icon,
  className = "h-4 w-4",
}: {
  icon: ScreenDefinition["icon"];
  className?: string;
}) {
  const Icon = iconMap[icon];
  return <Icon className={className} aria-hidden="true" />;
}
