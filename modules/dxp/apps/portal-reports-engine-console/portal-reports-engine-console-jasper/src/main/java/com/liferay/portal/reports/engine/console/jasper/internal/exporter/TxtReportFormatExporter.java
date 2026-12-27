/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.reports.engine.console.jasper.internal.exporter;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.reports.engine.ReportRequest;

import java.util.Map;

import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.export.JRTextExporter;
import net.sf.jasperreports.engine.export.JRTextExporterParameter;

/**
 * @author Michael C. Han
 * @author Brian Wing Shun Chan
 */
public class TxtReportFormatExporter extends JRReportFormatExporter {

	public TxtReportFormatExporter() {
		super(JRTextExporter::new);
	}

	@Override
	protected void setParameters(
		JRExporter jrExporter, ReportRequest reportRequest) {

		Map<String, String> reportParameters =
			reportRequest.getReportParameters();

		String characterEncoding = GetterUtil.getString(
			reportParameters.get(
				JRExporterParameter.CHARACTER_ENCODING.toString()),
			StringPool.UTF8);

		jrExporter.setParameter(
			JRTextExporterParameter.CHARACTER_ENCODING, characterEncoding);

		Float characterHeight = GetterUtil.getFloat(
			reportParameters.get(
				JRTextExporterParameter.CHARACTER_HEIGHT.toString()),
			11.9F);

		jrExporter.setParameter(
			JRTextExporterParameter.CHARACTER_HEIGHT, characterHeight);

		Float characterWidth = GetterUtil.getFloat(
			reportParameters.get(
				JRTextExporterParameter.CHARACTER_WIDTH.toString()),
			6.55F);

		jrExporter.setParameter(
			JRTextExporterParameter.CHARACTER_WIDTH, characterWidth);
	}

}