export default function selectFormatter(data, valueKey, labelKey) {
  return data.map((d) => {
    return { value: d[valueKey], label: d[labelKey] };
  });
}
