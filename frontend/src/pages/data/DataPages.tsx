import { ResourcePage } from "../ResourcePage";

export function AttachmentsPage() {
  return <ResourcePage routePath="/files/attachments" />;
}

export function ExcelTemplatesPage() {
  return <ResourcePage routePath="/excel/templates" />;
}

export function ExcelUploadsPage() {
  return <ResourcePage routePath="/excel/uploads" />;
}

export function ExcelDownloadsPage() {
  return <ResourcePage routePath="/excel/downloads" />;
}
