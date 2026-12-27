/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.reports.engine.console.jasper.internal.exporter;

import com.liferay.portal.reports.engine.ReportExportException;
import com.liferay.portal.reports.engine.ReportFormatExporter;
import com.liferay.portal.reports.engine.ReportRequest;
import com.liferay.portal.reports.engine.ReportResultContainer;

import java.util.function.Supplier;

import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;

/**
 * @author Michael C. Han
 * @author Brian Wing Shun Chan
 */
public class JRReportFormatExporter implements ReportFormatExporter {

	public JRReportFormatExporter(Supplier<JRExporter> jrExporterSupplier) {
		_jrExporterSupplier = jrExporterSupplier;
	}

	@Override
	public void format(
			Object report, ReportRequest reportRequest,
			ReportResultContainer reportResultContainer)
		throws ReportExportException {

		JRExporter jrExporter = _jrExporterSupplier.get();

		try {
			setParameters(jrExporter, reportRequest);

			jrExporter.setParameter(JRExporterParameter.JASPER_PRINT, report);
			jrExporter.setParameter(
				JRExporterParameter.OUTPUT_STREAM,
				reportResultContainer.getOutputStream());

			jrExporter.exportReport();
		}
		catch (Exception exception) {
			throw new ReportExportException(
				"Unable to export report using " + jrExporter.getClass(),
				exception);
		}
	}

	protected void setParameters(
		JRExporter jrExporter, ReportRequest reportRequest) {
	}

	private final Supplier<JRExporter> _jrExporterSupplier;

}