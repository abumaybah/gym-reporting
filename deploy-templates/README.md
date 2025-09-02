# gym-reporting-app

![Version: 0.1.0](https://img.shields.io/badge/Version-0.1.0-informational?style=flat-square) ![Type: application](https://img.shields.io/badge/Type-application-informational?style=flat-square) ![AppVersion: 1.0.0](https://img.shields.io/badge/AppVersion-1.0.0-informational?style=flat-square)

Helm chart for Gym Reporting Service - A microservice for generating and distributing gym performance reports

**Homepage:** <https://github.com/yourusername/gym-reporting-app>

## Maintainers

| Name | Email | Url |
| ---- | ------ | --- |
| Team 5 | team5@gym.com |  |

## Source Code

* <https://github.com/yourusername/gym-reporting-app>

## Requirements

| Repository | Name | Version |
|------------|------|---------|
| - | - | - |

## Values

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| affinity | object | `{}` | Pod affinity rules |
| autoscaling.enabled | bool | `true` | Enable autoscaling |
| autoscaling.maxReplicas | int | `10` | Maximum replicas |
| autoscaling.minReplicas | int | `2` | Minimum replicas |
| autoscaling.targetCPUUtilizationPercentage | int | `70` | Target CPU utilization |
| autoscaling.targetMemoryUtilizationPercentage | int | `80` | Target memory utilization |
| fullnameOverride | string | `""` | Override full name |
| image.pullPolicy | string | `"IfNotPresent"` | Image pull policy |
| image.repository | string | `"gym-reporting-app"` | Docker image repository |
| image.tag | string | `"latest"` | Image tag |
| imagePullSecrets[0].name | string | `"regcred"` | Docker registry secret |
| ingress.enabled | bool | `true` | Enable ingress |
| ingress.className | string | `"nginx"` | Ingress class |
| networkPolicy.enabled | bool | `true` | Enable network policy |
| replicaCount | int | `2` | Number of replicas |
| resources.limits.cpu | string | `"500m"` | CPU limit |
| resources.limits.memory | string | `"1Gi"` | Memory limit |
| resources.requests.cpu | string | `"250m"` | CPU request |
| resources.requests.memory | string | `"512Mi"` | Memory request |
| service.port | int | `8081` | Service port |
| service.type | string | `"ClusterIP"` | Service type |
| serviceAccount.create | bool | `true` | Create service account |

## Installation

```bash
helm install gym-reporting ./deploy-templates -n your-namespace